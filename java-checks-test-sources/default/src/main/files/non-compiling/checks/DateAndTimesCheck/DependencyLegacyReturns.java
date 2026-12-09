import java.security.cert.X509Certificate;
import java.time.Instant;
import java.util.Calendar;
import java.util.Date;
import javax.xml.datatype.XMLGregorianCalendar;

class DependencyLegacyReturns {
  Instant direct(X509Certificate certificate) {
    return certificate.getNotAfter().toInstant();
  }

  Instant local(X509Certificate certificate, boolean useStart) {
    Date date;
    if (useStart) {
      date = (certificate.getNotBefore());
    } else {
      date = certificate.getNotAfter();
    }
    return date.toInstant();
  }

  Instant calendar(XMLGregorianCalendar xmlCalendar) {
    Calendar calendar = xmlCalendar.toGregorianCalendar();
    return calendar.toInstant();
  }
}
