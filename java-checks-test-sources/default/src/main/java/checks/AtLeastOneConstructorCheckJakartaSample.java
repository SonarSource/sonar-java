package checks;

import jakarta.inject.Inject;

class InjectedService {
}

class JakartaInject {
  @jakarta.inject.Inject
  private InjectedService myService;
}

class JakartaImportedInject {
  @Inject
  private InjectedService myService;
}
