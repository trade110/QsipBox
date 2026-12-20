package ir.qsip.box;
import android.content.*;
import android.database.*;
import android.net.Uri;
import android.os.*;
import java.io.*;
public class Invites extends ContentProvider{
 static File dir(Context c){return new File(c.getCacheDir(),"invites");}
 static Uri write(Context c,byte[] png)throws IOException{
  File d=dir(c);d.mkdirs();File[] list=d.listFiles();
  if(list!=null)for(File f:list)if(f.lastModified()<System.currentTimeMillis()-3600000)f.delete();
  File file=new File(d,java.util.UUID.randomUUID()+".png");
  try(FileOutputStream out=new FileOutputStream(file)){out.write(png);}
  return Uri.parse("content://ir.qsip.box.plus.invites/"+file.getName());
 }
 File file(Uri u){
  if(u.getPath()==null||!u.getPath().matches("/[a-f0-9-]{36}\\.png"))throw new SecurityException();
  File f=new File(dir(getContext()),u.getLastPathSegment());
  if(f.lastModified()<System.currentTimeMillis()-3600000)throw new SecurityException();
  return f;
 }
 public boolean onCreate(){return true;}
 public String getType(Uri u){return "image/png";}
 public ParcelFileDescriptor openFile(Uri u,String mode)throws FileNotFoundException{
  if(!"r".equals(mode))throw new SecurityException();
  return ParcelFileDescriptor.open(file(u),ParcelFileDescriptor.MODE_READ_ONLY);
 }
 public Cursor query(Uri u,String[] p,String selection,String[] args,String order){
  File f=file(u);if(p==null)p=new String[]{"_display_name","_size"};
  MatrixCursor result=new MatrixCursor(p);MatrixCursor.RowBuilder r=result.newRow();
  for(String col:p)r.add("_display_name".equals(col)?"QsipBox.png":"_size".equals(col)?Long.valueOf(f.length()):null);
  return result;
 }
 public Uri insert(Uri u,ContentValues v){throw new SecurityException();}
 public int delete(Uri u,String s,String[] a){throw new SecurityException();}
 public int update(Uri u,ContentValues v,String s,String[] a){throw new SecurityException();}
}
