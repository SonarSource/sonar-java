package checks;

import java.util.List;
import java.util.function.Supplier;

class TextBlocksInComplexExpressionsCheckSample {


  Supplier<String> supplier = () -> """
    <project>
      <modelVersion>4.0.0</modelVersion>
      <parent>
        <groupId>com.mycompany.app</groupId>
        <artifactId>my-app</artifactId>
        <version>1</version>
      </parent>

      <groupId>com.mycompany.app</groupId>
      <artifactId>my-module</artifactId>
      <version>1</version>
    </project>
    """;

  void fun(List<String> listOfStrings) {
    listOfStrings.stream()

      .map(str -> {

        var b = !"""
          <project>
            <modelVersion>4.0.0</modelVersion>
            <parent>
              <groupId>com.mycompany.app</groupId>
              <artifactId>my-app</artifactId>
              <version>1</version>
            </parent>

            <groupId>com.mycompany.app</groupId>
            <artifactId>my-module</artifactId>
            <version>1</version>
          </project>
          """.equals(str);

        System.out.println("ABC");
        System.out.println("ABC");
        System.out.println("ABC");

        return 0;
      });

    listOfStrings.stream()

      .map(str -> !"""
        <project>
          <modelVersion>4.0.0</modelVersion>
          <parent>
            <groupId>com.mycompany.app</groupId>
            <artifactId>my-app</artifactId>
        """.equals(str));

    listOfStrings.stream()
      .map(str -> {
        return !"""
              <groupId>com.mycompany.app</groupId>
              <artifactId>my-app</artifactId>
          """.equals(str);
      });

    listOfStrings.stream()
      .map(str -> {
        return !"""





              <groupId>com.mycompany.app</groupId>
              <artifactId>my-app</artifactId>
          """.equals(str);
      });

    listOfStrings.stream()

      .map(str -> !"""
        <project>
          <parent>
            <groupId>com.mycompany.app</groupId>
        """.equals(str));

    String myTextBlock = """
      <project>
        <modelVersion>4.0.0</modelVersion>
        <parent>
          <groupId>com.mycompany.app</groupId>
          <artifactId>my-app</artifactId>
          <version>1</version>
        </parent>

        <groupId>com.mycompany.app</groupId>
        <artifactId>my-module</artifactId>
        <version>1</version>
      </project>
      """;

    listOfStrings.stream()
      .map(str -> !myTextBlock.equals(str));

    listOfStrings.stream()
      .map(str -> "ABC\nABC\nABC\nABC\nABC\nABC");
  }

}
