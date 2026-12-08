///////////////////////////////////////////////////////////////////////////////////////////////
//
// this a license header, we don't raise on it as it will not generate javadoc
//
///////////////////////////////////////////////////////////////////////////////////////////////
package checks;



/// don't use three slashes
import java.util.List;


/// This is a comment, but will be javadoc in java 23
public class CommentsMustStartWithCorrectNumberOfSlashesCheckSample {

  // This is a comment
  public void twoSlashes() {}

    ///This is a comment

  public void threeSlashes() {}

  //// This is a comment

  public void fourSlashes() {}

  public void insideMethod() {

    ///This is a comment
  }


  // //
  public void twoTimeTwoSlashes() {}

  // /// //// /////
  public void seriesOfSlashes(){}

  /*
   * multiline comment
   */

  /*
   * multiline comment with Slashes
   //
   ///
   ////
   */

  /**
   *
   * @param input A string input to be processed.
  //
  ///
  ////
   */

}
