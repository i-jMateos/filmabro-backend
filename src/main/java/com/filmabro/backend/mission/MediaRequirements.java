package com.filmabro.backend.mission;

import jakarta.persistence.Embeddable;

@Embeddable
public class MediaRequirements {

    private boolean requiresPhoto = false;
    private boolean requiresVideo = false;
    private boolean requiresVideoCall = false;

    public boolean isRequiresPhoto() {
        return requiresPhoto;
    }

    public void setRequiresPhoto(boolean requiresPhoto) {
        this.requiresPhoto = requiresPhoto;
    }

    public boolean isRequiresVideo() {
        return requiresVideo;
    }

    public void setRequiresVideo(boolean requiresVideo) {
        this.requiresVideo = requiresVideo;
    }

    public boolean isRequiresVideoCall() {
        return requiresVideoCall;
    }

    public void setRequiresVideoCall(boolean requiresVideoCall) {
        this.requiresVideoCall = requiresVideoCall;
    }
}
