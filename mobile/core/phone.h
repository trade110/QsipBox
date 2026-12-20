#pragma once
#ifdef __cplusplus
extern "C" {
#endif
int voice_start(const char *host,const char *extension,const char *password,const char *ca,int profile);
int voice_profile(int profile);
int voice_action(const char *command,const char *argument);
const char *voice_status(void);
void voice_stop(void);
#ifdef __cplusplus
}
#endif
int qs_start(const char*,const char*,const char*,const char*,int,int,int,const char*);
const char *qs_info(void);
int add_line(const char*,const char*,const char*,const char*,int,int,int,const char*,int);
unsigned qs_meter(void);
int qs_gain(int,int);
void qs_network(int,int);
int qs_rules(int);
int qs_identity(const char*,int,const char*,const char*,const char*);
