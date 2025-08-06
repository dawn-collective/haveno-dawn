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

import com.google.inject.Inject;
import com.google.inject.Singleton;
import haveno.common.UserThread;
import haveno.core.user.Preferences;
import lombok.extern.slf4j.Slf4j;

import java.util.function.Consumer;

@Slf4j
@Singleton
public class UpdateService {
    
    private final UpdateChecker updateChecker;
    private final Preferences preferences;
    private Consumer<String> updateFoundHandler;
    private Consumer<String> firstRunHandler;
    private boolean hasShownFirstRunDialog = false;
    
    @Inject
    public UpdateService(UpdateChecker updateChecker, Preferences preferences) {
        this.updateChecker = updateChecker;
        this.preferences = preferences;
    }
    
    /**
     * Sets the handler for when an update is found.
     */
    public void setUpdateFoundHandler(Consumer<String> updateFoundHandler) {
        this.updateFoundHandler = updateFoundHandler;
    }
    
    /**
     * Sets the handler for first run.
     */
    public void setFirstRunHandler(Consumer<String> firstRunHandler) {
        this.firstRunHandler = firstRunHandler;
    }
    
    /**
     * Check for updates if the user has enabled auto-update checks.
     * If this is the first run, show the preference dialog first.
     */
    public void checkForUpdatesIfEnabled() {
        // Check if this is the first run by looking if auto-update preference has been set
        if (!hasShownFirstRunDialog && !hasAutoUpdatePreferenceBeenSet()) {
            log.info("First run detected, showing update preference dialog");
            hasShownFirstRunDialog = true;
            if (firstRunHandler != null) {
                UserThread.execute(() -> firstRunHandler.accept(""));
            }
            return;
        }
        
        if (preferences.isAutoCheckForUpdates()) {
            log.info("Auto-update check is enabled, checking for updates");
            checkForUpdates();
        } else {
            log.debug("Auto-update check is disabled, skipping update check");
        }
    }
    
    /**
     * Manually check for updates regardless of preferences.
     */
    public void checkForUpdates() {
        updateChecker.checkForUpdate(
            this::onUpdateFound,
            this::onUpdateCheckFailed
        );
    }
    
    private void onUpdateFound(String latestVersion) {
        if (latestVersion != null && updateFoundHandler != null) {
            log.info("Update available: {}", latestVersion);
            updateFoundHandler.accept(latestVersion);
        }
    }
    
    private void onUpdateCheckFailed(String errorMessage) {
        log.warn("Update check failed: {}", errorMessage);
        // Could add a handler for failures if needed, but for now just log
    }
    
    private boolean hasAutoUpdatePreferenceBeenSet() {
        return preferences.getDontShowAgainMap().size() > 0 || 
               !preferences.getTraditionalCurrencies().isEmpty() ||
               !preferences.getCryptoCurrencies().isEmpty();
    }
}