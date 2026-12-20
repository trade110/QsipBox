set -eu
d=$(mktemp -d)
trap 'rm -rf "$d"' EXIT
keytool -genkeypair -alias room -keyalg EC -groupname secp256r1 -storetype PKCS12 -keystore "$d/room.p12" -storepass testing -dname CN=test -validity 2
javac -d "$d" src/Room.java tests/RoomTest.java
java -cp "$d" ir.qsip.box.RoomTest "$d/room.p12" "$@"
