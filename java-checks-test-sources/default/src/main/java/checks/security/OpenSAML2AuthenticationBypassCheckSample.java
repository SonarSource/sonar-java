package checks.security;

import org.opensaml.xml.parse.BasicParserPool;
import org.opensaml.xml.parse.StaticBasicParserPool;

class OpenSAML2AuthenticationBypassCheckSample {

  public void foo() {
    new StaticBasicParserPool().setIgnoreComments(false);
    new StaticBasicParserPool().setIgnoreComments(true);

    new BasicParserPool().setIgnoreComments(false);
    new BasicParserPool().setIgnoreComments(true);

    // OpenSAML3 is OK
    new net.shibboleth.utilities.java.support.xml.BasicParserPool().setIgnoreComments(false);
  }

}
