package checks.security;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.HashSet;
import java.util.Set;

class FilePermissionsCheckSample {
  private static final char READ = 'r';

  void characterPermissions(Path filePath) throws Exception {
    Files.setPosixFilePermissions(filePath, PosixFilePermissions.fromString("rwxrwx" + READ + "--"));

    Files.setPosixFilePermissions(filePath, PosixFilePermissions.fromString("rwxrwx--" + 'x'));

    Files.setPosixFilePermissions(filePath, PosixFilePermissions.fromString("rwxrwx--" + '-'));
  }

  // using PosixFilePermission to set file permissions 757
  public void setPermissions(Path filePath) throws Exception {

    Set<PosixFilePermission> perms = new HashSet<>();
    // user permission
    perms.add(PosixFilePermission.OWNER_READ);
    perms.add(PosixFilePermission.OWNER_WRITE);
    perms.add(PosixFilePermission.OWNER_EXECUTE);
    // group permissions
    perms.add(PosixFilePermission.GROUP_READ);
    perms.add(PosixFilePermission.GROUP_EXECUTE);
    // others permissions
    perms.add(PosixFilePermission.OTHERS_READ);
    perms.add(PosixFilePermission.OTHERS_WRITE);
    perms.add(PosixFilePermission.OTHERS_EXECUTE);

    Files.setPosixFilePermissions(filePath, perms);

    System.out.println(MyEnum.OTHERS_EXECUTE);
  }

  public void setPermissionsFromString(Path filePath, String permissions) throws Exception {
    Files.setPosixFilePermissions(filePath, PosixFilePermissions.fromString(permissions));
  }

  public void setOthersPermissionsHardCoded(Path filePath) throws Exception {
    Files.setPosixFilePermissions(filePath, PosixFilePermissions.fromString("rwxrwx---"));

    Files.setPosixFilePermissions(filePath, PosixFilePermissions.fromString("rwxrwxr--"));

    Files.setPosixFilePermissions(filePath, PosixFilePermissions.fromString("rwxrwx-w-"));
    Files.setPosixFilePermissions(filePath, PosixFilePermissions.fromString("rwxrwx--x"));

    Files.setPosixFilePermissions(filePath, PosixFilePermissions.fromString("rwxrwxrw-"));
    Files.setPosixFilePermissions(filePath, PosixFilePermissions.fromString("rwxrwxr-x"));
    Files.setPosixFilePermissions(filePath, PosixFilePermissions.fromString("rwxrwx-wx"));

    Files.setPosixFilePermissions(filePath, PosixFilePermissions.fromString("rwxrwxrwx"));

    Files.setPosixFilePermissions(filePath, PosixFilePermissions.fromString("invalid"));
  }

  public void setPermissionsUsingRuntimeExec(Runtime runtime, String filename, String[] args) throws Exception {
    runtime.exec("chmod 777 file.json");
    runtime.exec("chmod 775 file.json");
    runtime.exec("chmod 774 file.json");
    runtime.exec("chmod 771 file.json");
    runtime.exec("chmod 770 file.json");
    runtime.exec("chmod 1770 file.json");

    runtime.exec("chmod 770 777 file1.json file2.json");

    runtime.exec("/bin/chmod 777 file.json", new String[] {});
    runtime.exec("chmod 777 file.json", new String[] {}, new File(""));

    runtime.exec("chmod o+w file.json");
    runtime.exec("chmod o=rwx file.json");
    runtime.exec("chmod o-rwx file.json");
    runtime.exec("chmod +w file.json");
    runtime.exec("chmod a+w file.json");
    runtime.exec("chmod =rwx file.json");
    runtime.exec("chmod u=rwx,g=rx,o=r file.json");

    runtime.exec("mvn clean install");
    runtime.exec(new String[] {"mvn", "clean", "install"});
    runtime.exec(new String[] {"mvn", "sonar:sonar"});

    runtime.exec(new String[] {"chmod", "777", filename});
    runtime.exec(new String[] {"chmod", "770", filename});
    runtime.exec(new String[] {"/bin/chmod", "--recursive", "777", filename});
    runtime.exec(new String[] {"/bin/chmod", "--R", "770", filename});

    runtime.exec(new String[] {"/bin/chmod", "--recursive", filename});

    runtime.exec(args);
  }

  public void setPermissionsSafe(Path filePath) throws Exception {
    Set<PosixFilePermission> perms = new HashSet<>();
    // user permission
    perms.add(PosixFilePermission.OWNER_READ);
    perms.add(PosixFilePermission.OWNER_WRITE);
    perms.add(PosixFilePermission.OWNER_EXECUTE);
    // group permissions
    perms.add(PosixFilePermission.GROUP_READ);
    perms.add(PosixFilePermission.GROUP_EXECUTE);
    // others permissions removed
    perms.remove(PosixFilePermission.OTHERS_READ);
    perms.remove(PosixFilePermission.OTHERS_WRITE);
    perms.remove(PosixFilePermission.OTHERS_EXECUTE);

    Files.setPosixFilePermissions(filePath, perms);

    Set<PosixFilePermission> posixFilePermissions = Files.getPosixFilePermissions(filePath);
    if (posixFilePermissions.contains(PosixFilePermission.OTHERS_READ)) {
      // ...
    }
  }

  enum MyEnum { OTHERS_EXECUTE; }
  static void foo(MyEnum myEnumValue) { }
}
