/* SPDX-License-Identifier: GPL-2.0
 * cc -std=c11 -Wall -Wextra -Werror test.c -lcrypto -o test && ./test
 */
#ifdef NDEBUG
#error Assertions required
#endif
#include <assert.h>
#include <stdio.h>
#include "policy.h"
int main(void) {
    EVP_PKEY *key=EVP_PKEY_Q_keygen(NULL,NULL,"ED25519");
    unsigned char box[32]={42}, other[32]={43}, sig[64]={0};
    unsigned char msg[44]="QsipBox/v1/";
    memcpy(msg+11,box,32);
    assert(key && qb_verify(key,box,6,sig)==QB_FREE);
    assert(qb_can_add(QB_FREE,2) && !qb_can_add(QB_FREE,3));
    const enum qb_plan tiers[]={QB_TEAM,QB_BUSINESS,QB_UNLIMITED};
    for (unsigned i=0;i<3;i++) {
        msg[43]=tiers[i];
        size_t len=sizeof sig;
        EVP_MD_CTX *ctx=EVP_MD_CTX_new();
        assert(ctx && EVP_DigestSignInit(ctx,NULL,NULL,NULL,key)==1);
        assert(EVP_DigestSign(ctx,sig,&len,msg,sizeof msg)==1 && len==64);
        EVP_MD_CTX_free(ctx);
        enum qb_plan p=qb_verify(key,box,msg[43],sig);
        assert(p==tiers[i] && qb_can_add(p,p-1));
        assert(qb_can_add(p,p)==(p==QB_UNLIMITED));
        assert(qb_can_add(p,300)==(p==QB_UNLIMITED));
        assert(qb_verify(key,other,msg[43],sig)==QB_FREE);
        assert(qb_verify(key,box,i==0?30:6,sig)==QB_FREE);
        sig[0]^=1;
        assert(qb_verify(key,box,msg[43],sig)==QB_FREE);
    }
    EVP_PKEY_free(key);
    struct qb_budget boxcap={{5,1000,1500},{4,800,1200}};
    struct qb_peer peer={0,{{2,400,400},{1,100,100}}};
    struct qb_load call={1,200,300};
    assert(!qb_admit(&boxcap,&peer,QB_VOICE,call));
    peer.grants=QB_VOICE;
    assert(qb_admit(&boxcap,&peer,QB_VOICE,call));
    assert(!qb_admit(&boxcap,&peer,QB_VOICE|QB_RELAY,call));
    assert(!qb_admit(&boxcap,&peer,QB_VIDEO,call));
    peer.budget.used.calls++;
    assert(!qb_admit(&boxcap,&peer,QB_VOICE,call));
    peer.budget.used.calls--;
    call.up_kbps++;
    assert(!qb_admit(&boxcap,&peer,QB_VOICE,call));
    call.up_kbps=UINT64_MAX;
    assert(!qb_admit(&boxcap,&peer,QB_VOICE,call));
    puts("PASS: signed plans, seat boundaries, peer grants and budgets");
}
