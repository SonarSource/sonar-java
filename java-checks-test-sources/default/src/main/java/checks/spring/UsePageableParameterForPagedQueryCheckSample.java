package checks.spring;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.Repository;

import java.util.List;

public interface UsePageableParameterForPagedQueryCheckSample extends StandardInterface, Repository<Entity, String> {
  Page<Entity> findByName(String name);


  Slice<Entity> findByLastName(String lastName);

  Page<Entity> findByName(String name, Pageable pageable);

  Slice<Entity> findByLastName(String lastName, Pageable pageable);

  Page<Entity> getAll(MyPageable pageable);

  void randomMethod();

}

interface CrudRepo extends CrudRepository<Entity, String> {
  Page<Entity> findByName(String name);

  Page<Entity> findByName(String name, Pageable pageable);
}

interface StandardInterface {
  Slice<Entity> findByLastName(String lastName);
}

class CustomSpringRepoImplementation implements Repository<Entity, String> {
  Page<Entity> findByName(String name) {
    return new PageImpl<>(List.of(new Entity(name)));
  }
}

class NotASpringRepository {
  public Page<Entity> findByName(String name) {
    return new PageImpl<>(List.of(new Entity(name)));
  }
}

record Entity(String name) {

}

interface MyPageable extends Pageable {

}
