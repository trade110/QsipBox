#!/usr/bin/env bash
set -eu
d=$(mktemp -d)
trap 'rm -rf "$d"' EXIT
sed 's/^package ir.qsip.box;/package ir.voice;/' src/Room.java > "$d/Room.java"
keytool -genkeypair -alias room -keyalg EC -groupname secp256r1 -storetype PKCS12 -keystore "$d/room.p12" -storepass testing -dname CN=test -validity 2
cat > "$d/Direct.java" <<'JAVA'
package ir.voice;
import java.net.*;
import java.security.*;
import java.security.cert.X509Certificate;
import javax.net.ssl.*;
import java.util.concurrent.TimeUnit;
class Direct {
 public static void main(String[] args)throws Exception{
  KeyStore ks=KeyStore.getInstance("PKCS12");
  char[] pw="testing".toCharArray();
  try(java.io.InputStream in=new java.io.FileInputStream(args[0])){ks.load(in,pw);}
  KeyManagerFactory km=KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
  km.init(ks,pw);
  SSLContext ctx=SSLContext.getInstance("TLS");ctx.init(km.getKeyManagers(),null,null);
  Room host=new Room("200");host.configure("200,201",new String[1]);
  host.pin=Room.fingerprint((X509Certificate)ks.getCertificate("room"));
  Room.run(()->host.serve(ctx,"::","",""));
  for(int i=0;i<100&&host.context==null;i++)Thread.sleep(20);
  String[] q=host.invite("201","box.test",5,2).split("/");
  assert q.length==6&&q[5].equals("D");
  TeamRoom client=new TeamRoom(q[2]);
  assert InetAddress.getAllByName(q[1]).length==2;
  Socket broken=new Socket(){
   @Override public void connect(SocketAddress a,int t)throws java.io.IOException{throw new NoRouteToHostException();}
  };
  TeamRoom.run(()->client.join(q[1],q[3],q[4],broken));
  for(int i=0;i<100&&!host.waiting.contains("201");i++)Thread.sleep(40);
  assert broken.isClosed()&&host.waiting.contains("201"):client.issue;
  host.decide("201",true);
  client.send("200","test");
  assert "201test".equals(host.inbox.poll(3,TimeUnit.SECONDS));
  host.send("201","ok");
  assert "200ok".equals(client.inbox.poll(3,TimeUnit.SECONDS));
  assert host.ticket("201").isEmpty();
  client.stop();host.stop();
  TeamRoom timeout=new TeamRoom("201");
  timeout.join("127.0.0.1",q[3],q[4],new Socket(){
   @Override public void connect(SocketAddress a,int t)throws java.io.IOException{throw new SocketTimeoutException();}
  });
  assert timeout.issue.equals("timeout");
  System.out.println("PASS simulated route failure, real TLS fallback, single-use, approval, two-way messages and timeout");
 }
}
JAVA
java -m jdk.compiler/com.sun.tools.javac.Main -d "$d" "$d/Room.java" mobile/android/src/main/java/ir/voice/TeamRoom.java "$d/Direct.java"
printf '127.0.0.1 box.test\n::1 box.test\n' > "$d/hosts"
java -Djava.net.preferIPv6Addresses=true -Djdk.net.hosts.file="$d/hosts" -ea -cp "$d" ir.voice.Direct "$d/room.p12"