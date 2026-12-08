package checks;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import java.util.List;

public class OneToManyMappingCheckSample {

  @Entity
  class Author {
    @OneToMany

    private List<Book> books;
  }

  @Entity
  class Book {
    @ManyToOne
    private Author author;
  }


  @Entity
  class AuthorWithMappedBy {
    @OneToMany(mappedBy = "author")
    private List<BookWithAuthor> books;
  }

  @Entity
  class BookWithAuthor {
    @ManyToOne
    @JoinColumn(name = "author_id")
    private AuthorWithMappedBy author;
  }


  @Entity
  class AuthorWithJoinColumn {
    @OneToMany
    @JoinColumn(name = "author_id")
    private List<BookNoRef> books;
  }

  @Entity
  class BookNoRef {
    // No reference back to Author
  }

  @Entity
  class AuthorUnidirectional {
    @OneToMany
    private List<AnotherBook> books;
  }

  @Entity
  class AnotherBook {
    // No reference back
  }


  @Entity
  class AuthorWithJoinTable {
    @OneToMany
    @JoinTable(name = "author_books")
    private List<BookWithJoinTable> books;
  }

  @Entity
  class BookWithJoinTable {
    // No reference back
  }

  // Property-access: noncompliant getter
  @Entity
  class AuthorPropertyAccess {
    private List<BookPropertyAccess> books;

    @OneToMany
    public List<BookPropertyAccess> getBooks() {
      return books;
    }
  }

  @Entity
  class BookPropertyAccess {
    // No reference back
  }

  // Property-access: compliant with mappedBy
  @Entity
  class AuthorPropertyAccessMappedBy {
    private List<BookPropertyAccessMappedBy> books;

    @OneToMany(mappedBy = "author")
    public List<BookPropertyAccessMappedBy> getBooks() {
      return books;
    }
  }

  @Entity
  class BookPropertyAccessMappedBy {
    @ManyToOne
    private AuthorPropertyAccessMappedBy author;
  }

  // Property-access: compliant with @JoinColumn
  @Entity
  class AuthorPropertyAccessJoinColumn {
    private List<BookPropertyAccessJoinColumn> books;

    @OneToMany
    @JoinColumn(name = "author_id")
    public List<BookPropertyAccessJoinColumn> getBooks() {
      return books;
    }
  }

  @Entity
  class BookPropertyAccessJoinColumn {
    // No reference back
  }

  // Property-access: compliant with @JoinTable
  @Entity
  class AuthorPropertyAccessJoinTable {
    private List<BookPropertyAccessJoinTable> books;

    @OneToMany
    @JoinTable(name = "author_books2")
    public List<BookPropertyAccessJoinTable> getBooks() {
      return books;
    }
  }

  @Entity
  class BookPropertyAccessJoinTable {
    // No reference back
  }
}
