package myapp.output;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.GroupLayout.Alignment;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.TextArea;
import javafx.scene.text.*;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import myapp.core.Status;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class ConsoleWindow extends Application {

   AsciiArt asciiArt = new AsciiArt();

   // define your offsets here
   private double xOffset = 0;
   private double yOffset = 0;

   private double resX = 640;
   private double resY = 360;

   private double textOffsetX = 180;
   private double textOffsetY = 180;

   String STANDBY = "Standing By";
   String LISTENING = "Listening";
   String ARMED = "Armed";

   private static ConsoleWindow instance;

   public static ConsoleWindow getInstance() {
      return instance;
   }

   @Override
   public void start(Stage primaryStage) throws Exception {
      TextArea text = InitializeText(resX);
      Text designText = InitializeDesign(resX);
      Text title = InitializeTitle(resX);
      Text status = InitalizeStatus(resX);
      InitializeOutputDisplay(resX, outputArt);
      InitializeVolumeDisplay(resX, volumeIcon);
      // ImageView arc = InitializeImage();

      Font loaded = Font.loadFont(
            getClass().getResourceAsStream("/myapp/resources/fonts/JetBrainsMono-Bold.ttf"), 18);

      String family = (loaded != null) ? loaded.getFamily() : "Consolas";
      System.out.println("Using font: " + family);

      title.setFont(Font.font(family, 20));
      text.setFont(Font.font("Consolas", 14));
      status.setFont(Font.font(family, 15));
      activeStatus.setFont(Font.font(family, 15));
      applyStatus(null);
      designText.setFont(Font.font("Consolas", FontWeight.BOLD, 3));
      centerArc();

      primaryStage = SetScene(primaryStage);
      instance = this;
   }

   Stage SetScene(Stage primaryStage) {
      primaryStage.initStyle(StageStyle.TRANSPARENT);

      Pane root = new Pane(text, title, designText, status, activeStatus, headphoneBox, volumeBox);

      // capture initial click position relative to the scene
      root.setOnMousePressed(event -> {
         xOffset = event.getSceneX();
         yOffset = event.getSceneY();
      });

      // move the stage based on screen coordinates minus the initial offset
      root.setOnMouseDragged(event -> {
         primaryStage.setX(event.getScreenX() - xOffset);
         primaryStage.setY(event.getScreenY() - yOffset);
      });

      Scene scene = new Scene(root, resX, resY);

      root.getStyleClass().add("console");
      text.getStyleClass().add("console");
      title.getStyleClass().add("title");
      designText.getStyleClass().add("arc");
      status.getStyleClass().add("status");
      activeStatus.getStyleClass().add("status-active");

      scene.setFill(Color.TRANSPARENT);
      scene.getStylesheets().add(new java.io.File("src/myapp/resources/theme.css").toURI().toString());
      // scene.getStylesheets().add(getClass().getResource("/fontstyle.css").toExternalForm());
      primaryStage.setScene(scene);

      double bottomRightX = Screen.getPrimary().getVisualBounds().getMaxX();
      double bottomRightY = Screen.getPrimary().getVisualBounds().getMaxY();

      double offSetX = 25;
      double offSetY = 50;

      primaryStage.show();

      // set the offset
      primaryStage.setX(bottomRightX - primaryStage.getWidth() - offSetX);
      primaryStage.setY(bottomRightY - primaryStage.getHeight() - offSetY);

      primaryStage.setAlwaysOnTop(true);

      return primaryStage;
   }

   TextArea text = new TextArea();
   TextArea outputDeviceDisplay = new TextArea();
   Text designText = new Text();
   Text title = new Text();
   Text status = new Text();
   Text activeStatus = new Text();

   private static final double TEXT_X = 20;
   private static final double TEXT_Y = 50;
   private static final double TEXT_RIGHT_MARGIN = 250;
   private static final double TEXT_BOTTOM_MARGIN = 20;

   private void centerArc() {
      double boxRight = resX - TEXT_RIGHT_MARGIN; // right edge of the text box (390)
      double centerX = (boxRight + resX) / 2; // middle of the free space (515)
      double artWidth = designText.getLayoutBounds().getWidth(); // measured width of the ASCII art
      designText.setX(centerX - artWidth / 2);
   }

   public Text InitializeTitle(double resX) {
      title.setText("JARVIS Ver. 1.0 \n");

      // title.setFont(Font.font("verdana", FontWeight.BOLD, FontPosture.REGULAR,
      // 10));
      // title.setFill(Color.WHITE);

      title.setWrappingWidth(resX);

      title.setTextAlignment(TextAlignment.LEFT);

      title.setX(20);
      title.setY(35);

      title.setLineSpacing(2);

      return title;
   }

   public TextArea InitializeText(double resX) {

      text.getStyleClass().add("console");

      text.setLayoutX(TEXT_X);
      text.setLayoutY(TEXT_Y);

      // 2. Autosize to fit within resX and resY
      text.setPrefWidth(resX - TEXT_X - TEXT_RIGHT_MARGIN);
      text.setPrefHeight(resY - TEXT_Y - TEXT_BOTTOM_MARGIN - 100);

      // 3. Text Wrapping & Styling (Black text, 2px line spacing, inner top padding)
      text.setWrapText(true);

      text.setEditable(false);
      text.setFocusTraversable(false);

      return text;
   }

   public void SetText(String targetText) {
      // if (t.getText().equals("JARVIS Ver. 1.0 \n")) {
      // t.setText("JARVIS Ver. 1.0 \n" + text);
      // } else {
      // t.setText(t.getText() + "\n" + text);
      // }
      Platform.runLater(() -> text.appendText(targetText + "\n"));
   }

   public Text InitializeDesign(double resX) {
      designText.setText(asciiArt.asciiArt());

      designText.setTextAlignment(TextAlignment.LEFT);

      designText.setX(450);
      designText.setY(150);

      designText.setLineSpacing(-0.4);

      return designText;
   }

   private static final double CONSOLE_HEIGHT = 190;
   private static final double GAP = 10;
   private final Text outputArt = new Text();
   double consoleBottom = TEXT_Y + CONSOLE_HEIGHT;
   private final double headphoneBoxWidth = resY - TEXT_BOTTOM_MARGIN - (consoleBottom + GAP);
   StackPane headphoneBox;
   StackPane volumeBox;

   public void InitializeOutputDisplay(double resX, Text display) {

      headphoneBox = new StackPane(display);

      // the art goes inside the box
      headphoneBox.getStyleClass().add("panel");
      headphoneBox.setStyle("-fx-background-color: transparent;");

      double consoleBottom = TEXT_Y + CONSOLE_HEIGHT;
      headphoneBox.setLayoutX(TEXT_X);
      headphoneBox.setLayoutY(consoleBottom + GAP);
      headphoneBox.setPrefSize(
            headphoneBoxWidth,
            headphoneBoxWidth);

      headphoneBox.setAlignment(Pos.CENTER);

      display.setFont(Font.font("Consolas", FontWeight.BOLD, 2));
      display.setLineSpacing(-0.4);
      display.getStyleClass().add("icon");
   }

   public void ChangeOutputDisplay(String art) {
      Platform.runLater(() -> outputArt.setText(art));
   }

   private static final double GAPFROMVOLUME = 20;
   Text volumeIcon = new Text(cleanArt(asciiArt.volumeIconArt()));
   private final double VolumeIconOffset = 10;

   public void InitializeVolumeDisplay(double resX, Text display) {

      volumeBox = new StackPane(display);

      // the art goes inside the box
      volumeBox.getStyleClass().add("panel");
      volumeBox.setStyle("-fx-background-color: transparent;");

      volumeBox.setLayoutX(TEXT_X + headphoneBoxWidth + GAPFROMVOLUME);
      volumeBox.setLayoutY(consoleBottom + GAP);
      volumeBox.setPrefSize(
            resX - TEXT_X - TEXT_RIGHT_MARGIN - headphoneBoxWidth - GAPFROMVOLUME,
            headphoneBoxWidth);

      volumeBox.setAlignment(Pos.CENTER_LEFT);
      display.setTranslateX(VolumeIconOffset);

      display.setFont(Font.font("Consolas", FontWeight.BOLD, 2));
      display.setLineSpacing(-0.4);
      display.getStyleClass().add("icon");
   }

   private static final double STATUS_X = 450;
   private static final String MARKER = "+ ";
   private static final String NO_MARKER = "  ";

   public Text InitalizeStatus(double resX) {
      for (Text node : new Text[] { status, activeStatus }) {
         node.setTextAlignment(TextAlignment.LEFT);
         node.setY(35);
         node.setLineSpacing(5);
      }
      return status;
   }

   public void SetStatus(Status targetStatus) {
      Platform.runLater(() -> {
         applyStatus(targetStatus);
      });
   }

   public void applyStatus(Status active) {
      Status[] order = { Status.STANDBY, Status.LISTENING, Status.ARMED };
      String[] names = { STANDBY, LISTENING, ARMED };

      StringBuilder labels = new StringBuilder(); // inactive lines
      StringBuilder highlight = new StringBuilder(); // marker + active line

      for (int i = 0; i < order.length; i++) {
         boolean isActive = (order[i] == active);
         labels.append(isActive ? "" : names[i]);
         highlight.append(isActive ? MARKER + names[i] : "");

         if (i < order.length - 1) { // newline between lines, not after the last one
            labels.append("\n");
            highlight.append("\n");
         }
      }

      status.setText(labels.toString());
      activeStatus.setText(highlight.toString());

      // labels start at STATUS_X; the active line starts one marker-width earlier, so
      // "+ " sits in front
      Text measure = new Text(MARKER);
      measure.setFont(activeStatus.getFont());
      status.setX(STATUS_X);
      activeStatus.setX(STATUS_X - measure.getLayoutBounds().getWidth());
   }

   private static String cleanArt(String art) {
      List<String> lines = new ArrayList<>(Arrays.asList(art.split("\n")));

      lines.replaceAll(String::stripTrailing);

      while (!lines.isEmpty() && lines.get(0).isBlank())
         lines.remove(0);
      while (!lines.isEmpty() && lines.get(lines.size() - 1).isBlank())
         lines.remove(lines.size() - 1);

      int minIndent = Integer.MAX_VALUE;
      for (String line : lines) {
         if (line.isBlank())
            continue;
         int indent = line.length() - line.stripLeading().length();
         minIndent = Math.min(minIndent, indent);
      }

      final int cut = (minIndent == Integer.MAX_VALUE) ? 0 : minIndent;
      lines.replaceAll(line -> line.length() >= cut ? line.substring(cut) : "");

      return String.join("\n", lines);
   }

   public String getHeadphones() {
      return cleanArt(asciiArt.headphoneArt());
   }

   public String getSpeakers() {
      return cleanArt(asciiArt.speakerArt());
   }
}
