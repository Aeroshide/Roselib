package com.aeroshide.rose_bush.api.networking.updater;

public final class UpdateResult {
    public enum Status {
        UP_TO_DATE,
        UPDATE_AVAILABLE,
        ALERT
    }

    private static final UpdateResult UP_TO_DATE_INSTANCE = new UpdateResult(Status.UP_TO_DATE, null, null, null);

    private final Status status;
    private final String latestVersion;
    private final String downloadUrl;
    private final String message;

    private UpdateResult(Status status, String latestVersion, String downloadUrl, String message) {
        this.status = status;
        this.latestVersion = latestVersion;
        this.downloadUrl = downloadUrl;
        this.message = message;
    }

    public static UpdateResult upToDate() {
        return UP_TO_DATE_INSTANCE;
    }

    public static UpdateResult available(String latestVersion, String downloadUrl) {
        return new UpdateResult(Status.UPDATE_AVAILABLE, latestVersion, downloadUrl, null);
    }

    public static UpdateResult available(String latestVersion, String downloadUrl, String message) {
        return new UpdateResult(Status.UPDATE_AVAILABLE, latestVersion, downloadUrl, message);
    }

    public static UpdateResult alert(String latestVersion, String downloadUrl, String message) {
        return new UpdateResult(Status.ALERT, latestVersion, downloadUrl, message);
    }

    public Status getStatus() {
        return this.status;
    }

    public String getLatestVersion() {
        return this.latestVersion;
    }

    public String getDownloadUrl() {
        return this.downloadUrl;
    }

    public String getMessage() {
        return this.message;
    }

    public boolean hasUpdate() {
        return this.status == Status.UPDATE_AVAILABLE || this.status == Status.ALERT;
    }
}
