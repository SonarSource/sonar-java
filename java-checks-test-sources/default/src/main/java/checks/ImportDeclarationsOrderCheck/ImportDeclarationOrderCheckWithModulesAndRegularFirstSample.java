package checks.ImportDeclarationsOrderCheck;

// fix@qf1 {{Reorganize imports}}

// Module import not first, regular first
import java.sql.Date;
import java.util.List;
import module java.base;
import static java.util.Collections.*;
import static java.lang.System.out;

class ImportDeclarationOrderCheckWithModulesAndRegularFirstSample {
}
