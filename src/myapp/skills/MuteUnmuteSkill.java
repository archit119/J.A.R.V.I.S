package myapp.skills;

import myapp.system.VolumeControl;

public class MuteUnmuteSkill implements Skill{

    VolumeControl volumeControl;

    public MuteUnmuteSkill(VolumeControl volumeControl) {
        this.volumeControl = volumeControl;
    }

    public boolean canHandle(String input){
        if(input.contains("mute") || input.contains("unmute")) return true;
        return false;
    } 


    public String handleInput(String input){
        String out = "";

        // ORDER MATTERS HERE
        // because mute is a subset of unmute, we check unmute first then mute
        if(input.contains("unmute")) {
            // do the mute
            volumeControl.UnmuteSystem();
            out = "> Unmuting system volume";
        }
        else if(input.contains("mute")) {
            // do the unmute
            volumeControl.MuteSystem();
            out = "> Muting system volume";
        }

        return out;
    }    
}
