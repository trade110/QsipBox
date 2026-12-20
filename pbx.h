#pragma once
int pb_start(const char*,int,const char*,const char*,const char*,const char*,int,const char*,const char*,const char*,int,int);
void pb_stop(void);
const char *pb_info(void);
void pb_tick(void);
int pb_action(const char*);
int pb_line(int,const char*,const char*,int,const char*,const char*,const char*,int,int);
int pb_plan(int count,const char **fields);
int pb_codecs(const char *order);
int pb_center(int,const char*,int,int,int,const char*,int);
