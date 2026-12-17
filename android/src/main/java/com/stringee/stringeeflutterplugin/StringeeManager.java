package com.stringee.stringeeflutterplugin;

import java.util.HashMap;
import java.util.Map;

/**
 * Process-wide registry for client, track, renderer, and screen-capture bridge objects.
 *
 * <p>Calls belong to their {@link ClientWrapper}, because clients of the same user receive the
 * same call ID.</p>
 */
public class StringeeManager {

    private static StringeeManager instance;
    private final Map<String, ClientWrapper> clientMap = new HashMap<>();
    private final Map<String, Map<String, Object>> localViewOption = new HashMap<>();
    private final Map<String, Map<String, Object>> remoteViewOption = new HashMap<>();
    private final Map<String, VideoTrackManager> tracksMap = new HashMap<>();

    private ScreenCaptureManager captureManager;

    /** Returns the lazily created registry singleton. */
    public static synchronized StringeeManager getInstance() {
        if (instance == null) {
            instance = new StringeeManager();
        }

        return instance;
    }

    /** Returns clients keyed by Dart UUID. */
    public Map<String, ClientWrapper> getClientMap() {
        return clientMap;
    }

    /**
     * Finds a first-generation call when only its call ID is known, as for a video platform view.
     *
     * <p>Several clients of one user can hold the same call. The one being answered or made wins
     * over the ones that only received it.</p>
     */
    public CallWrapper findCall(String callId) {
        CallWrapper found = null;
        for (ClientWrapper clientWrapper : clientMap.values()) {
            CallWrapper call = clientWrapper.callWrapper(callId);
            if (call != null && (found == null || call.isEngaged())) {
                found = call;
            }
        }
        return found;
    }

    /** Finds a Call2 instance by call ID with the same preference as {@link #findCall}. */
    public Call2Wrapper findCall2(String callId) {
        Call2Wrapper found = null;
        for (ClientWrapper clientWrapper : clientMap.values()) {
            Call2Wrapper call = clientWrapper.call2Wrapper(callId);
            if (call != null && (found == null || call.isEngaged())) {
                found = call;
            }
        }
        return found;
    }

    /** Returns pending local-renderer options keyed by call ID. */
    public Map<String, Map<String, Object>> getLocalViewOptions() {
        return localViewOption;
    }

    /** Returns pending remote-renderer options keyed by call ID. */
    public Map<String, Map<String, Object>> getRemoteViewOptions() {
        return remoteViewOption;
    }

    /** Returns conference tracks keyed by local or server track ID. */
    public Map<String, VideoTrackManager> getTracksMap() {
        return tracksMap;
    }

    /** Returns the active screen-capture manager, or {@code null}. */
    public ScreenCaptureManager getCaptureManager() {
        return captureManager;
    }

    /** Stores the active {@code captureManager}. */
    public void setCaptureManager(ScreenCaptureManager captureManager) {
        this.captureManager = captureManager;
    }
}
