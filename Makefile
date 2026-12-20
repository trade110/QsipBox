include $(PJ)/build.mak
box: pbx.c pbx.h tests/box.c
	$(APP_CC) $(APP_CFLAGS) -std=gnu11 -Wall -I. pbx.c tests/box.c -o box $(APP_LDFLAGS) $(APP_LDLIBS)
peer: tests/peer.c
	$(APP_CC) $(APP_CFLAGS) -std=gnu11 tests/peer.c -o peer $(APP_LDFLAGS) $(APP_LDLIBS)
test: box peer
	python3 tests/calls.py

interop: box
	test -f "$(QSIP_CORE)/phone.c"
	$(APP_CC) $(APP_CFLAGS) -std=gnu11 -I"$(QSIP_CORE)" tests/qsip-client.c -o qsip-client $(APP_LDFLAGS) $(APP_LDLIBS)
	python3 tests/interop.py
