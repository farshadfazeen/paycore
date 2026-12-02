package payroll.management.system.ui;
import java.util.*;
import java.util.prefs.*;
import java.time.Instant;
/** Local activity history, not a tamper-proof audit trail. */
final class ActivityLog {
 static final class Entry { final String key, kind, message; final Instant time; final boolean read; Entry(String k,String t,String m,Instant at,boolean r){key=k;kind=t;message=m;time=at;read=r;} }
 static Preferences node(String user){return WorkspacePrefs.account(user).node("activity");}
 static synchronized boolean add(String user,String kind,String message){try{Preferences n=node(user);String key=String.format(Locale.ROOT,"%019d-%s",System.currentTimeMillis(),UUID.randomUUID());n.put(key,kind+"\n0\n"+message);String[] keys=n.keys();Arrays.sort(keys);for(int i=0;i<keys.length-200;i++)n.remove(keys[i]);n.flush();return true;}catch(BackingStoreException|RuntimeException e){System.err.println("Activity history unavailable: "+e);return false;}}
 static synchronized java.util.List<Entry> list(String user)throws BackingStoreException{Preferences n=node(user);String[] keys=n.keys();Arrays.sort(keys,Collections.reverseOrder());java.util.List<Entry> out=new ArrayList<>();for(String k:keys){String[] v=n.get(k,"").split("\n",3);if(v.length==3)out.add(new Entry(k,v[0],v[2],Instant.ofEpochMilli(Long.parseLong(k.substring(0,19))),v[1].equals("1")));}return out;}
 static synchronized void markAll(String user)throws BackingStoreException{Preferences n=node(user);for(Entry e:list(user))n.put(e.key,e.kind+"\n1\n"+e.message);n.flush();}
 static synchronized void clear(String user)throws BackingStoreException{Preferences n=node(user);n.clear();n.flush();}
}
