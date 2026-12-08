package checks;

public class StringConcatToTextBlockCheckSample {
  
  private static final int SOME_INT = 5;
  
  public static void main(String[] args) {

    String s = "<html>\n" +

               "    <body>\n" +
               "        <tag>\n" +
               "        </tag>\n" +
               "    </body>\n" +
               "</html>";

    String s333 = "<html>\\n" +
               "    <body>\\n" +
               "        <tag>\\n" +
               "        </tag>\\n" +
               "    </body>\\n" +
               "</html>";

    String s1 = "<html>\n" +

               "    <body>" +
               "        <tag>" +
               "        </tag>" +
               "    </body>\n" +
               "</html>";

    String s2 = "<html>" +

               "    <body>\n" +  
               "        <tag>" +
               "        </tag>" +
               "    </body>\n" +
               "</html>";

    String s3 = "<html>" +

               "    <body>\n" +  
               "        <tag>" +
                123 +
               "        </tag>" +
               "    </body>\n" +
               "</html>";

    String s4 = "<html>" +
               "    <body>\n" +  
               "        <tag>" +
               "        </tag>" +
               "    </body>" +
               "</html>";
    
    int i1 = 100 + 250;
    int i2 = 100;

    String s5 = "<html>\n" +
                "    <body>\n" +
                "        <tag>\n" +
                i2 +
                "        </tag>\n" +
                "    </body>\n" +
                "</html>";

    String s6 = "<html>\n" +
                "    <body>" +
                "        <tag>\n" +
                SOME_INT +
                "        </tag>\n" +
                "    </body>\n" +
                "</html>";
    
    System.out.println(SOME_INT);

    System.out.println("\\n-" +
      "\\n-\\n");

    System.out.println("-\n-\n-\n-\n-" +
      "\n-\n");

    System.out.println("<html>\n" +
      "    <body>\n" +
      (
        "        <tag>\n" +
          "          xxx\n" +
          "        </tag>\n"
      ) +
      "    </body>\n" +
      "</html>");

    String e = "aaaaaabcdeeeeeeeeeef\n" + "abcdef\n";
    String f = "aaaaaaaaaaaaaaabcdef\nabc" + "def\n";
    String h = "123456\n1234567777777777777777777777\n" + "\n";
    String g = "1234567\n123456777777777777777777777\n" + "\n";

  }
}
