package checks.tests;

import org.junit.jupiter.api.Test;
import org.mockito.stubbing.OngoingStubbing;

import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MockitoStubbingChainCheckSample {

  interface UserRepository {
    User findUser(long id);
    void deleteUser(long id);
    User saveUser(User user);
  }

  record User(String name) {}

  @Test
  void incompleteWhen() {
    UserRepository repo = mock(UserRepository.class);
    when(repo.findUser(42));

  }

  @Test
  void completeWhen() {
    UserRepository repo = mock(UserRepository.class);
    when(repo.findUser(42)).thenReturn(new User("Alice"));
    when(repo.findUser(43)).thenThrow(new RuntimeException());
    when(repo.findUser(44)).thenAnswer(inv -> new User("Bob"));
    when(repo.findUser(45)).thenCallRealMethod();
  }

  @Test
  void incompleteDoMethods() {
    UserRepository repo = mock(UserRepository.class);
    doReturn(new User("Alice"));

    doThrow(new RuntimeException());
    doAnswer(inv -> null);
    doNothing();
    doCallRealMethod();
  }

  @Test
  void incompleteDoChainMissingMethodCall() {
    UserRepository repo = mock(UserRepository.class);
    doThrow(new RuntimeException()).when(repo);

  }

  @Test
  void completeDoMethods() {
    UserRepository repo = mock(UserRepository.class);
    doReturn(new User("Alice")).when(repo).findUser(42);
    doThrow(new RuntimeException()).when(repo).deleteUser(99);
    doAnswer(inv -> new User("Bob")).when(repo).saveUser(new User("Bob"));
    doNothing().when(repo).deleteUser(1);
    doCallRealMethod().when(repo).findUser(1);
  }

  @Test
  void whenStoredInVariable() {
    UserRepository repo = mock(UserRepository.class);
    OngoingStubbing<User> stub = when(repo.findUser(42));
    stub.thenReturn(new User("Alice"));
  }

  @Test
  void whenStoredViaAssignment() {
    UserRepository repo = mock(UserRepository.class);
    OngoingStubbing<User> stub;
    stub = when(repo.findUser(42));
    stub.thenReturn(new User("Alice"));
  }

  @Test
  void incompleteWhenInsideLambda() {
    UserRepository repo = mock(UserRepository.class);
    org.junit.jupiter.api.Assertions.assertThrows(RuntimeException.class, () -> {
      when(repo.findUser(1));
    });
  }

  @Test
  void completeWhenInsideLambda() {
    UserRepository repo = mock(UserRepository.class);
    org.junit.jupiter.api.Assertions.assertThrows(RuntimeException.class, () -> {
      when(repo.findUser(1)).thenReturn(new User("Alice"));
    });
  }

  OngoingStubbing<User> helperMethod(UserRepository repo) {
    return when(repo.findUser(42));
  }
}

