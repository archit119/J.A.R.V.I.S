package myapp.output;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Rectangle2D;
import javafx.geometry.VPos;
import javafx.scene.Scene;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import myapp.core.Status;

public class ConsoleWindow extends Application {

   private static final double WINDOW_WIDTH = 640;
   private static final double WINDOW_HEIGHT = 360;
   private static final double SCREEN_MARGIN_RIGHT = 25;
   private static final double SCREEN_MARGIN_BOTTOM = 50;
   private static final String THEME_PATH = "src/myapp/resources/theme.css";

   private static final String TITLE_FONT_PATH = "/myapp/resources/fonts/JetBrainsMono-Bold.ttf";
   private static final String MONOSPACE_FONT = "Consolas";
   private static final double FONT_LOAD_SIZE = 18;
   private static final double ART_LINE_SPACING = -0.4;

   private static final String TITLE_TEXT = "JARVIS Ver. 1.0 \n";
   private static final double TITLE_X = 20;
   private static final double TITLE_Y = 35;
   private static final double TITLE_LINE_SPACING = 2;
   private static final double TITLE_FONT_SIZE = 20;

   private static final double CONSOLE_X = 20;
   private static final double CONSOLE_Y = 50;
   private static final double CONSOLE_RIGHT_MARGIN = 250;
   private static final double CONSOLE_BOTTOM_MARGIN = 20;
   private static final double BOTTOM_PANEL_HEIGHT = 30; // this controls how far away the bottom of console is from bottom of window
   private static final double CONSOLE_FONT_SIZE = 14;
   private static final double CONSOLE_HEIGHT = WINDOW_HEIGHT - CONSOLE_Y - CONSOLE_BOTTOM_MARGIN - BOTTOM_PANEL_HEIGHT;
   private static final double CONSOLE_BOTTOM = CONSOLE_Y + CONSOLE_HEIGHT;


   private static final String STANDBY_LABEL = "Standing By";
   private static final String LISTENING_LABEL = "Listening";
   private static final String ARMED_LABEL = "Armed";
   private static final Status[] STATUS_ORDER = { Status.STANDBY, Status.LISTENING, Status.ARMED };
   private static final String[] STATUS_LABELS = { STANDBY_LABEL, LISTENING_LABEL, ARMED_LABEL };
   private static final String MARKER = "+ ";
   private static final double STATUS_X = 450;
   private static final double STATUS_Y = 35;
   private static final double STATUS_LINE_SPACING = 5;
   private static final double STATUS_FONT_SIZE = 15;

   private static final double ARC_Y = 150;
   private static final double ARC_FONT_SIZE = 3;

   private static final double OUTPUT_ICON_FONT_SIZE = 2;

   private static final String VOLUME_TEXT = "VOL [■■■■■■□□□□] 60%";
   private static final double VOLUME_GAP = 30;
   private static final double VOLUME_X = CONSOLE_X;
   private static final double VOLUME_Y = CONSOLE_BOTTOM + VOLUME_GAP;
   private static final double VOLUME_FONT_SIZE = 15;

   private static ConsoleWindow instance;

   private final AsciiArt asciiArt = new AsciiArt();

   private double dragOffsetX = 0;
   private double dragOffsetY = 0;

   private final TextArea consoleArea = new TextArea();
   private final Text title = new Text();
   private final Text status = new Text();
   private final Text activeStatus = new Text();
   private final Text arcReactor = new Text();
   private final Text outputIcon = new Text();
   private final Text volumeText = new Text();
   private final Text outputArt = new Text();

   public static ConsoleWindow getInstance() {
      return instance;
   }

   @Override
   public void start(Stage stage) {
      initializeTitle();
      initializeConsole();
      initializeStatus();
      initializeArcReactor();
      initializeOutputIcon();
      initializeVolumeDisplay();

      applyFonts();
      applyStatus(null);
      centerArcReactor();
      centerVolumeBar();

      setupScene(stage);
      instance = this;
   }

   public void SetText(String targetText) {
      Platform.runLater(() -> consoleArea.appendText(targetText + "\n"));
   }

   public void SetStatus(Status targetStatus) {
      Platform.runLater(() -> applyStatus(targetStatus));
   }

   public void ChangeOutputDisplay(String art) {
      Platform.runLater(() -> outputArt.setText(art));
   }

   public void ChangeVolumeBar(String volumeBar) {
      Platform.runLater(() -> volumeText.setText(volumeBar));
   }

   public void applyStatus(Status active) {
      StringBuilder labels = new StringBuilder();
      StringBuilder highlight = new StringBuilder();

      for (int i = 0; i < STATUS_ORDER.length; i++) {
         boolean isActive = (STATUS_ORDER[i] == active);
         labels.append(isActive ? "" : STATUS_LABELS[i]);
         highlight.append(isActive ? MARKER + STATUS_LABELS[i] : "");

         if (i < STATUS_ORDER.length - 1) {
            labels.append("\n");
            highlight.append("\n");
         }
      }

      status.setText(labels.toString());
      activeStatus.setText(highlight.toString());

      Text markerMeasure = new Text(MARKER);
      markerMeasure.setFont(activeStatus.getFont());
      status.setX(STATUS_X);
      activeStatus.setX(STATUS_X - markerMeasure.getLayoutBounds().getWidth());
   }

   private void setupScene(Stage stage) {
      stage.initStyle(StageStyle.TRANSPARENT);

      Pane root = new Pane(consoleArea, title, arcReactor, status, activeStatus, outputIcon, volumeText);
      root.getStyleClass().add("console");

      root.setOnMousePressed(event -> {
         dragOffsetX = event.getSceneX();
         dragOffsetY = event.getSceneY();
      });

      root.setOnMouseDragged(event -> {
         stage.setX(event.getScreenX() - dragOffsetX);
         stage.setY(event.getScreenY() - dragOffsetY);
      });

      Scene scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);
      scene.setFill(Color.TRANSPARENT);
      scene.getStylesheets().add(new File(THEME_PATH).toURI().toString());

      stage.setScene(scene);
      stage.show();
      placeInBottomRightCorner(stage);
      stage.setAlwaysOnTop(true);
   }

   private void placeInBottomRightCorner(Stage stage) {
      Rectangle2D screen = Screen.getPrimary().getVisualBounds();
      stage.setX(screen.getMaxX() - stage.getWidth() - SCREEN_MARGIN_RIGHT);
      stage.setY(screen.getMaxY() - stage.getHeight() - SCREEN_MARGIN_BOTTOM);
   }

   private void applyFonts() {
      Font loaded = Font.loadFont(getClass().getResourceAsStream(TITLE_FONT_PATH), FONT_LOAD_SIZE);
      String family = (loaded != null) ? loaded.getFamily() : MONOSPACE_FONT;
      System.out.println("Using font: " + family);

      title.setFont(Font.font(family, TITLE_FONT_SIZE));
      status.setFont(Font.font(family, STATUS_FONT_SIZE));
      activeStatus.setFont(Font.font(family, STATUS_FONT_SIZE));

      consoleArea.setFont(Font.font(MONOSPACE_FONT, CONSOLE_FONT_SIZE));
      arcReactor.setFont(Font.font(MONOSPACE_FONT, FontWeight.BOLD, ARC_FONT_SIZE));
      outputIcon.setFont(Font.font(MONOSPACE_FONT, FontWeight.BOLD, OUTPUT_ICON_FONT_SIZE));
      volumeText.setFont(Font.font(MONOSPACE_FONT, FontWeight.BOLD, VOLUME_FONT_SIZE));
   }

   private void initializeTitle() {
      title.setText(TITLE_TEXT);
      title.setWrappingWidth(WINDOW_WIDTH);
      title.setX(TITLE_X);
      title.setY(TITLE_Y);
      title.setLineSpacing(TITLE_LINE_SPACING);
      title.getStyleClass().add("title");
   }

   private void initializeConsole() {
      consoleArea.setLayoutX(CONSOLE_X);
      consoleArea.setLayoutY(CONSOLE_Y);
      consoleArea.setPrefWidth(WINDOW_WIDTH - CONSOLE_X - CONSOLE_RIGHT_MARGIN);
      consoleArea.setPrefHeight(CONSOLE_HEIGHT);
      consoleArea.setWrapText(true);
      consoleArea.setEditable(false);
      consoleArea.setFocusTraversable(false);
      consoleArea.getStyleClass().add("console");
   }

   private void initializeStatus() {
      for (Text node : new Text[] { status, activeStatus }) {
         node.setY(STATUS_Y);
         node.setLineSpacing(STATUS_LINE_SPACING);
      }
      status.getStyleClass().add("status");
      activeStatus.getStyleClass().add("status-active");
   }

   private void initializeArcReactor() {
      arcReactor.setText(asciiArt.asciiArt());
      arcReactor.setY(ARC_Y);
      arcReactor.setLineSpacing(ART_LINE_SPACING);
      arcReactor.getStyleClass().add("arc");
   }

   private void initializeOutputIcon() {
      outputIcon.setLineSpacing(ART_LINE_SPACING);
      outputIcon.getStyleClass().add("icon");
   }

   private void initializeVolumeDisplay() {
      volumeText.setText(VOLUME_TEXT);
      volumeText.setWrappingWidth(WINDOW_WIDTH);
      volumeText.setX(VOLUME_X);
      volumeText.setLineSpacing(ART_LINE_SPACING);
      volumeText.setTextOrigin(VPos.TOP);
      volumeText.getStyleClass().add("icon");
   }

   private void centerArcReactor() {
      double freeSpaceLeft = WINDOW_WIDTH - CONSOLE_RIGHT_MARGIN;
      double freeSpaceCenter = (freeSpaceLeft + WINDOW_WIDTH) / 2;
      double artWidth = arcReactor.getLayoutBounds().getWidth();
      arcReactor.setX(freeSpaceCenter - artWidth / 2);
   }

   private void centerVolumeBar() {
      double spaceTop = CONSOLE_BOTTOM;
      double spaceBottom = WINDOW_HEIGHT;
      double textHeight = volumeText.getLayoutBounds().getHeight();
      volumeText.setY(spaceTop + (spaceBottom - spaceTop - textHeight) / 2);
   }

   private static String cleanArt(String art) {
      List<String> lines = new ArrayList<>(Arrays.asList(art.split("\n")));

      lines.replaceAll(String::stripTrailing);

      while (!lines.isEmpty() && lines.get(0).isBlank()) {
         lines.remove(0);
      }
      while (!lines.isEmpty() && lines.get(lines.size() - 1).isBlank()) {
         lines.remove(lines.size() - 1);
      }

      int minIndent = Integer.MAX_VALUE;
      for (String line : lines) {
         if (line.isBlank()) {
            continue;
         }
         int indent = line.length() - line.stripLeading().length();
         minIndent = Math.min(minIndent, indent);
      }

      final int cut = (minIndent == Integer.MAX_VALUE) ? 0 : minIndent;
      lines.replaceAll(line -> line.length() >= cut ? line.substring(cut) : "");

      return String.join("\n", lines);
   }
}