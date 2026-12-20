set -eu
d=$(mktemp -d)
trap 'rm -rf "$d"' EXIT
keytool -genkeypair -alias room -keyalg EC -groupname secp256r1 -storetype PKCS12 -keystore "$d/room.p12" -storepass testing -dname CN=test -validity 2
sed 's/^package ir.voice;/package ir.qsip.box;/' mobile/android/src/main/java/ir/voice/TeamRoom.java >"$d/TeamRoom.java"
javac -d "$d" src/Room.java "$d/TeamRoom.java" tests/TeamWire.java
java -cp "$d" ir.qsip.box.TeamWire "$d/room.p12"
