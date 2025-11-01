package backend;

import java.net.*;
import java.io.*;

public class DataFetcher {
    // Offline version: reads from data file via server's cache, not used in this offline build,
    // kept for compatibility. We rely on server endpoints instead.
    public static String getDistrictData(String district) {
        return "{\"error\":\"This build serves offline preloaded data via /api/districts\"}";
    }
}
