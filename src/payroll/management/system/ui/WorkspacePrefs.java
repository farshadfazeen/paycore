package payroll.management.system.ui;
import java.util.prefs.Preferences;
import java.util.Base64;
import java.nio.charset.StandardCharsets;
public final class WorkspacePrefs {
 static final Preferences P=Preferences.userNodeForPackage(WorkspacePrefs.class);
 static Preferences account(String user){return P.node("accounts").node(Base64.getUrlEncoder().withoutPadding().encodeToString(user.getBytes(StandardCharsets.UTF_8)));}
 static boolean expand(){return P.getBoolean("expand",true);}
 public static boolean confirmLogout(){return P.getBoolean("confirmLogout",true);}
 static String name(String user){return account(user).get("name",P.get("name."+user,user));}
}
