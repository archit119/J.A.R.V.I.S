package myapp.output;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import myapp.system.VolumeControl;

public class VolumeMonitor {

    ConsoleWindow consoleWindow;
    VolumeControl volumeControl;

    public void start() {
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleWithFixedDelay(() -> updateUI(GetCurrentVolume()), 1, 3, TimeUnit.SECONDS);

        Runtime.getRuntime().addShutdownHook(new Thread(scheduler::shutdown));
    }

    public VolumeMonitor (ConsoleWindow consoleWindow, VolumeControl volumeControl) {
        this.consoleWindow = consoleWindow;
        this.volumeControl = volumeControl;
    }

    // volume must be a value from 0 to 100
    public void updateUI(float volume) {

        float normalizedVolume = volume/100;

        int volumePercent = (int) (volume);
        int noSquares = Math.round(normalizedVolume * 10);
        int noEmptySquares = 10 - noSquares;

        String fullSquares = "■" .repeat(noSquares);
        String emptySquares = "□".repeat(noEmptySquares);
        String volumeBar = "VOL [" + fullSquares + emptySquares + "] " + volumePercent + "%";
        consoleWindow.ChangeVolumeBar(volumeBar);
    }

    float GetCurrentVolume() {
        try {
            // System.out.println(Thread.currentThread().getName() + " read volume: " + volumeControl.GetCurrentVolume());
            return (float) volumeControl.GetCurrentVolume();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
