package checks.spring;

import javax.ws.rs.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;

import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.OK;

public class StatusCodesOnResponseCheckSample {

  class User {
  }

  @Controller
  class UserController {

    ResponseEntity<Object> responseEntity = ResponseEntity.ok().build();

    public ResponseEntity<User> getOkUser() {
      return ResponseEntity.ok(new User());
    }

    public ResponseEntity<User> getBadReqUser() {
      return ResponseEntity.badRequest().build();
    }

    public ResponseEntity<User> foo() {
      User user = getUserObject();
      if (user == null) {
        return ResponseEntity.notFound().build();
      } else {
        return ResponseEntity.ok(user);
      }
    }

    public ResponseEntity<User> bar(boolean b) {
      if (b) {
        try {
          return ResponseEntity.notFound().build();
        } catch (Exception e) {
          return ResponseEntity.status(INTERNAL_SERVER_ERROR).build();
        }
      }
      return ResponseEntity.ok(new User());
    }

    public ResponseEntity<User> bar2(boolean b) {
      if (b) {
        try {
          return ResponseEntity.ok().build();
        } catch (Exception e) {
          return ResponseEntity.status(INTERNAL_SERVER_ERROR).build();
        }
      }
      return ResponseEntity.ok(new User());
    }

    public ResponseEntity<User> boo() {
      try {
        User user = getUserObject();
        if (user == null) {
          return ResponseEntity.notFound().build();
        } else {
          return ResponseEntity.ok(user);
        }
      } catch (NotFoundException e) {
        return ResponseEntity.status(HttpStatus.OK).build();
      } catch (Exception e) {
        return ResponseEntity.status(INTERNAL_SERVER_ERROR).build();
      }
    }

    public ResponseEntity<User> getUserNoncompliant() {

      try {
        return ResponseEntity.status(INTERNAL_SERVER_ERROR).body(new User());

      } catch (NotFoundException e) {
        return ResponseEntity.status(OK).build();

      } catch (Exception e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
      }
    }

    public ResponseEntity<User> getUserNoncompliant2() {
      try {
        return ResponseEntity.badRequest().build();

      } catch (NotFoundException e) {
        return ResponseEntity.ok().build();
      } catch (Exception e) {
        return ResponseEntity.status(getHttpStatus()).build();
      }
    }

    public ResponseEntity<User> getUserNoncompliant3() {
      try {
        return ResponseEntity.notFound().build();
      } catch (NotFoundException e) {
        return ResponseEntity.ok().build();
      } catch (Exception e) {
        return ResponseEntity.notFound().build();
      }
    }

    public ResponseEntity<User> getUser() {
      return ResponseEntity.status(OK).build();
    }

    public ResponseEntity<User> getUser2() {
      return ResponseEntity.status(INTERNAL_SERVER_ERROR).build();
    }

    public ResponseEntity<User> getUserCompliant() {
      try {
        return ResponseEntity.ok(new User());
      } catch (NotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
      } catch (Exception e) {
        return ResponseEntity.status(INTERNAL_SERVER_ERROR).build();
      }
    }

    public ResponseEntity<User> getUserCompliant2() {
      try {
        return ResponseEntity.status(OK).build();
      } catch (NotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
      }
    }
  }

  private HttpStatus getHttpStatus() {
    return HttpStatus.NOT_FOUND;
  }

  private User getUserObject() {
    User user = new User();
    if (user.hashCode() == 0) {
      return user;
    }
    return null;
  }

}
