package checks;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Formatter;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Stream;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.checkerframework.common.reflection.qual.UnknownClass;

public class DefaultEncodingUsageCheckSample {
  void myMethod(byte[] bytes, java.io.File file, OutputStream outputStream, java.io.FileDescriptor fileDescriptor) throws IOException {
    new String(bytes);
    new String(bytes, 0, 1);
    "".getBytes();
    "".getBytes(0, 0, bytes, 0);
    new java.io.ByteArrayOutputStream().toString();
    new FileReader("fileName");
    new FileReader(file);

    new FileReader(new java.io.FileDescriptor());
    new FileWriter(file);
    new FileWriter(file, true);
    new FileWriter(new java.io.FileDescriptor());
    new FileWriter("fileName");
    new FileWriter("fileName", true);
    new FileWriter("fileName", StandardCharsets.UTF_8, true); // java 11 - not resolved if not build with java 11, valid
    new InputStreamReader(new java.io.FileInputStream(""));
    new OutputStreamWriter(outputStream);
    new PrintStream(file);
    new PrintStream(outputStream);
    new PrintStream(outputStream, true);
    new PrintStream("fileName");
    new PrintWriter(file);
    new PrintWriter(outputStream);
    new PrintWriter(outputStream, true);
    new PrintWriter("fileName");
    new Formatter("");
    new Formatter(file);
    new Formatter(outputStream);
    new Scanner(file);
    new java.util.Scanner(new java.io.FileInputStream(""));
    FileReader reader1 = null;
    FileReader reader2 = new FileReader(file);

    FileReader reader3 = new FileReader(file, StandardCharsets.UTF_8);
    FileReader reader4 = new FileReader(fileDescriptor);
    FileReader reader5 = new FileReader("filename");
    FileReader reader6 = new FileReader("filename", StandardCharsets.UTF_8);
    java.io.Reader reader7 = fileReader();
    FileWriter writer1 = null;
    java.io.Writer writer2 = fileWriter();
    FileWriter writer3 = new FileWriter(file);

    FileWriter writer4 = new FileWriter(fileDescriptor);
    FileWriter writer5 = new FileWriter(file, true);
    FileWriter writer6 = new FileWriter(file, StandardCharsets.UTF_8);
    FileWriter writer7 = new FileWriter(file, StandardCharsets.UTF_8, true);
    FileWriter writer8 = new FileWriter("filename");
    FileWriter writer9 = new FileWriter("filename", true);
    FileWriter writer10 = new FileWriter("filename", StandardCharsets.UTF_8);
    FileWriter writer11 = new FileWriter("filename", StandardCharsets.UTF_8, true);


    new String("");
    "".length();
    new java.io.ByteArrayOutputStream().toString("UTF-8");
    UnknownClass unknown;
  }
  
  FileReader fileReader() {
    return null;
  }
  
  FileWriter fileWriter() {
    return null;
  }

  void commons_io(Reader reader, Writer writer, InputStream input, OutputStream output, String s, CharSequence charSequence, byte[] bytes,
                  java.net.URI uri, java.net.URL url, char[] chars, StringBuffer buffer, Collection<?> lines) throws IOException {
    IOUtils.copy(input, writer);
    IOUtils.copy(reader, output);
    IOUtils.readLines(input);
    IOUtils.toByteArray(reader);
    IOUtils.toCharArray(input);
    IOUtils.toInputStream(charSequence);
    IOUtils.toInputStream(s);
    IOUtils.toString(bytes);
    IOUtils.toString(uri);
    IOUtils.toString(url);
    IOUtils.toString(url, StandardCharsets.UTF_8);
    IOUtils.write(chars, output);
    IOUtils.write(charSequence, output);
    IOUtils.write(buffer, output);
    IOUtils.write(s, output);
    IOUtils.write(s, output,  StandardCharsets.UTF_8);
    IOUtils.writeLines(lines, "\n", output);
  }

  void commons_fileutils(File file, CharSequence charSequence) throws IOException {
    FileUtils.readFileToString(file);

    FileUtils.readLines(file);
    FileUtils.write(file, charSequence);
    FileUtils.write(file, charSequence, false);
    FileUtils.writeStringToFile(file, "data");
  }

  void commons_io_with_null(Reader reader, Writer writer, InputStream input, OutputStream output, String s, CharSequence charSequence, byte[] bytes,
                  java.net.URI uri, java.net.URL url, char[] chars, StringBuffer buffer, Collection<?> lines) throws IOException {
    IOUtils.copy(input, writer, (String) null);
    IOUtils.copy(input, writer, ((String) (((null)))));

    IOUtils.copy(reader, output, (String) null);
    IOUtils.readLines(input, (String) null);
    IOUtils.toByteArray(reader, (String) null);
    IOUtils.toCharArray(input, (String) null);
    IOUtils.toInputStream(charSequence, (String) null);
    IOUtils.toInputStream(s, (String) null);
    IOUtils.toString(bytes, (String) null);
    IOUtils.toString(uri, (String) null);
    IOUtils.toString(url, (String) null);
    IOUtils.toString(url, (java.nio.charset.Charset) null);
    IOUtils.write(chars, output, (String) null);
    IOUtils.write(charSequence, output, (String) null);
    IOUtils.write(buffer, output, (String) null);
    IOUtils.write(s, output, (String) null);
    IOUtils.writeLines(lines, "\n", output, (String) null);
  }

  void commons_fileutils_with_null(File file, CharSequence charSequence) throws IOException {
    FileUtils.readFileToString(file, (java.nio.charset.Charset) null);

    FileUtils.readLines(file, (java.nio.charset.Charset) null);
    FileUtils.write(file, charSequence, (java.nio.charset.Charset) null);
    FileUtils.write(file, charSequence, (java.nio.charset.Charset) null, false);
    FileUtils.writeStringToFile(file, "data", (java.nio.charset.Charset) null);
  }

  static class MethodReferences {
    void usageOfConstructorReference(String resourcePath) throws IOException {
      try (InputStream is = MethodReferences.class.getResourceAsStream(resourcePath)) {
        Optional.ofNullable(is)
          .map(InputStreamReader::new)

          .map(reader -> reader.hashCode() + 1);
      }
    }

    String usageOfMethodReference(checks.File file) throws Exception {
      return myMap(FileUtils::readFileToString, file);

    }

    // We need an interface for FileUtils::readFileToString that allows throwing an exception.
    interface IOFunction<T, R> {
      R apply(T input) throws IOException;
    }

    String myMap(IOFunction<checks.File, String> mapper, checks.File file) throws IOException {
      return mapper.apply(file);
    }

    Optional<String> goodExamples() {
      return Optional.of("good")
        .map(String::new)
        .map(String::toUpperCase);
    }

    Stream<ByteArrayOutputStream> goodBaos() {
      return Stream.generate(ByteArrayOutputStream::new);
    }
  }
}
