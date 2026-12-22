/* SPDX-License-Identifier: GPL-2.0
 * Standalone prototype. Not wired into the Android release.
 */
#ifndef QSIP_BOX_POLICY_H
#define QSIP_BOX_POLICY_H
#include <stdint.h>
#include <string.h>
#include <openssl/evp.h>

/* Sign exactly "QsipBox/v1/" + 32 raw bytes of Box public key fingerprint
 * + one tier byte. The official app must pin the issuer key independently.
 * No issuer secret belongs on a Box. Permanent grants only. */
enum qb_plan { QB_FREE=3, QB_TEAM=6, QB_BUSINESS=30, QB_UNLIMITED=255 };
static inline enum qb_plan qb_verify(EVP_PKEY *issuer, const unsigned char box[32],
                                     unsigned char tier, const unsigned char sig[64]) {
    if (!issuer || !box || !sig || EVP_PKEY_id(issuer)!=EVP_PKEY_ED25519 ||
        (tier!=QB_TEAM && tier!=QB_BUSINESS && tier!=QB_UNLIMITED)) return QB_FREE;
    unsigned char msg[44]="QsipBox/v1/";
    memcpy(msg+11,box,32);
    msg[43]=tier;
    EVP_MD_CTX *ctx=EVP_MD_CTX_new();
    if (!ctx) return QB_FREE;
    int ok=EVP_DigestVerifyInit(ctx,NULL,NULL,NULL,issuer)==1 &&
           EVP_DigestVerify(ctx,sig,64,msg,sizeof msg)==1;
    EVP_MD_CTX_free(ctx);
    return ok ? (enum qb_plan)tier : QB_FREE;
}

/* Count enabled unique local Plus accounts only. Check in the same transaction
 * as enabling the account. Never delete existing accounts on downgrade. */
static inline int qb_can_add(enum qb_plan plan,uint64_t enabled) {
    switch(plan) {
    case QB_UNLIMITED: return 1;
    case QB_TEAM: case QB_BUSINESS: case QB_FREE: return enabled<(uint64_t)plan;
    default: return 0;
    }
}

enum qb_service { QB_VOICE=1, QB_VIDEO=2, QB_CHAT=4, QB_QUEUE=8, QB_RELAY=16 };
struct qb_load { uint64_t calls,up_kbps,down_kbps; };
struct qb_budget { struct qb_load limit,used; };
struct qb_peer { unsigned grants; struct qb_budget budget; };
static inline int qb_fits(uint64_t used,uint64_t cap,uint64_t extra) {
    return used<=cap && extra<=cap-used;
}
static inline int qb_room(const struct qb_budget *b,struct qb_load x) {
    return qb_fits(b->used.calls,b->limit.calls,x.calls) &&
           qb_fits(b->used.up_kbps,b->limit.up_kbps,x.up_kbps) &&
           qb_fits(b->used.down_kbps,b->limit.down_kbps,x.down_kbps);
}
/* Pure admission decision. Caller authenticates the peer, calculates demand,
 * checks and reserves both budgets under one lock, then releases on teardown.
 * No generic IP routing or PSTN/NGN service. Closed by default. */
static inline int qb_admit(const struct qb_budget *box,const struct qb_peer *peer,
                           unsigned services,struct qb_load cost) {
    const unsigned known=QB_VOICE|QB_VIDEO|QB_CHAT|QB_QUEUE|QB_RELAY;
    if (!box || !peer || !services || (services & ~known) ||
        (peer->grants & services)!=services) return 0;
    if ((services & (QB_VOICE|QB_VIDEO|QB_QUEUE)) && !cost.calls) return 0;
    if (!cost.up_kbps && !cost.down_kbps) return 0;
    return qb_room(box,cost) && qb_room(&peer->budget,cost);
}
#endif
