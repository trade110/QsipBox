include $(PJ)/build.mak
probe: core/phone.c tests/probe.c core/phone.h
	$(APP_CC) $(APP_CFLAGS) -std=gnu11 -Wall -Icore tests/probe.c -o probe $(APP_LDFLAGS) $(APP_LDLIBS)
test: probe
	python3 tests/test.py

register: core/phone.c tests/register.c
	$(APP_CC) $(APP_CFLAGS) -std=gnu11 -Icore tests/register.c -o register $(APP_LDFLAGS) $(APP_LDLIBS)
multi: core/phone.c tests/multi.c
	$(APP_CC) $(APP_CFLAGS) -std=gnu11 -Icore tests/multi.c -o multi $(APP_LDFLAGS) $(APP_LDLIBS)
device: core/phone.c tests/device.c
	$(APP_CC) $(APP_CFLAGS) -std=gnu11 -Icore tests/device.c -o device $(APP_LDFLAGS) $(APP_LDLIBS)
