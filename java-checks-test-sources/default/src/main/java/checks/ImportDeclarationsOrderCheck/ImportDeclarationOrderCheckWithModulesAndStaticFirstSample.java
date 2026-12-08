package checks.ImportDeclarationsOrderCheck;

// fix@qf1 {{Reorganize imports}}

// Module import not first, static first
import static java.util.Collections.*;
import static java.lang.System.out;
import module java.base;
import java.sql.Date;
import java.util.List;

class ImportDeclarationOrderCheckWithModulesAndStaticFirstSample {
}
