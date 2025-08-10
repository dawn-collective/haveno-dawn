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
      private static final String ACCEPT_HEADER_VALUE = "application/vnd.github+json";
      private static final String ACCEPT_HEADER_KEY = "Accept";
     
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
                  String response = httpClient.get("", ACCEPT_HEADER_KEY, ACCEPT_HEADER_VALUE);
                 String latestVersion = parseLatestStableVersion(response);
                 
                 if (latestVersion != null && Version.isNewVersion(latestVersion, Version.VERSION)) {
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