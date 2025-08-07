/*
 * This file is part of Haveno-dawn.
 *
 * Haveno-dawn is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or (at
 * your option) any later version.
 *
 * Haveno-dawn is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE. See the GNU Affero General Public
 * License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with Haveno-dawn. If not, see <http://www.gnu.org/licenses/>.
 */

 package haveno.core.update;

 import com.google.gson.JsonArray;
 import com.google.gson.JsonElement;
 import com.google.gson.JsonObject;
 import com.google.gson.JsonParser;
 import com.google.inject.Inject;
 import com.google.inject.Singleton;
 import haveno.common.UserThread;
 import haveno.common.app.Version;
 import haveno.core.provider.HttpClientProvider;
 import haveno.network.http.HttpClient;
 import lombok.extern.slf4j.Slf4j;
 
 import java.util.function.Consumer;
 
 @Slf4j
 @Singleton
 public class UpdateChecker extends HttpClientProvider {
     
     private static final String GITHUB_RELEASES_URL = "https://api.github.com/repos/dawn-collective/haveno-dawn/releases";
     private static final String ACCEPT_HEADER = "application/vnd.github+json";
     
     @Inject
     public UpdateChecker(HttpClient httpClient) {
         super(httpClient, GITHUB_RELEASES_URL, false); // Don't ignore Tor proxy
     }
     
     /**
      * Checks for the latest stable release asynchronously.
      * 
      * @param onSuccess Callback called with the latest version if a newer version is available, null if up to date
      * @param onFailure Callback called with error message if the check fails
      */
     public void checkForUpdate(Consumer<String> onSuccess, Consumer<String> onFailure) {
         UserThread.runAfterRandomDelay(() -> {
             try {
                 log.info("Checking for updates...");
                 String response = httpClient.get("", ACCEPT_HEADER, ACCEPT_HEADER);
                 String latestVersion = parseLatestStableVersion(response);
                 
                 if (latestVersion != null && isNewerVersion(latestVersion, Version.VERSION)) {
                     log.info("New version available: {} (current: {})", latestVersion, Version.VERSION);
                     UserThread.execute(() -> onSuccess.accept(latestVersion));
                 } else {
                     log.info("No update available. Current version: {}, Latest: {}", Version.VERSION, latestVersion);
                     UserThread.execute(() -> onSuccess.accept(null));
                 }
                 
             } catch (Exception e) {
                 log.warn("Failed to check for updates: {}", e.getMessage());
                 UserThread.execute(() -> onFailure.accept("Failed to check for updates: " + e.getMessage()));
             }
         }, 1, 5); // Random 1-5 seconds delay
     }
     
     /**
      * Compare two version strings with optional trailing letter.
      */
     private static boolean isNewerVersion(String v1, String v2) {
        java.util.regex.Pattern p = java.util.regex.Pattern.compile("([0-9]+)\\.([0-9]+)\\.([0-9]+)([a-z]?)");
        java.util.regex.Matcher m1 = p.matcher(v1);
        java.util.regex.Matcher m2 = p.matcher(v2);
        m1.matches();
        m2.matches();
        for (int i = 1; i <= 3; i++) {
            int a = Integer.parseInt(m1.group(i)), b = Integer.parseInt(m2.group(i));
            if (a != b) return a > b;
        }
        String s1 = m1.group(4), s2 = m2.group(4);
        if (s1.isEmpty()) return false;
        if (s2.isEmpty()) return true;
        return s1.compareTo(s2) > 0;
    }

     /**
      * Parses the GitHub API response to extract the latest stable version.
      * 
      * @param jsonResponse The JSON response from GitHub API
      * @return The latest stable version tag, or null if none found
      */
     private String parseLatestStableVersion(String jsonResponse) {
         try {
             JsonArray releases = JsonParser.parseString(jsonResponse).getAsJsonArray();
             
             for (JsonElement releaseElement : releases) {
                 JsonObject release = releaseElement.getAsJsonObject();
                 
                 boolean isDraft = release.get("draft").getAsBoolean();
                 boolean isPrerelease = release.get("prerelease").getAsBoolean();
                 
                 if (!isDraft && !isPrerelease) {
                     String tagName = release.get("tag_name").getAsString();
                     return tagName.startsWith("v") ? tagName.substring(1) : tagName;
                 }
             }
             
             log.warn("No stable release found in GitHub API response");
             return null;
             
         } catch (Exception e) {
             log.error("Failed to parse GitHub releases response", e);
             return null;
         }
     }
 }