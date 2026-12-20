include $(PJ)/build.mak
all:
	$(APP_CC) $(APP_CFLAGS) -std=gnu11 -fPIC -shared -I../core ../core/phone.c bridge.c -o libvoice.so $(APP_LDFLAGS) $(APP_LDLIBS) -llog -landroid -Wl,-z,max-page-size=16384 -Wl,--no-undefined
