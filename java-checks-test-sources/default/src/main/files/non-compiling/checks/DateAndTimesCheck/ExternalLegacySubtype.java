import checks.LegacyDateSubtype;
import java.util.Date;

class ExternalLegacySubtype {
  long use(LegacyDateSubtype.Provider provider) {
    LegacyDateSubtype supplied;
    supplied = provider.get();
    Date field = supplied.date;
    Date result = supplied.date();
    return supplied.getTime() + field.getTime() + result.getTime();
  }
}
