/*
 * This file is part of Haveno.
 *
 * Haveno is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or (at
 * your option) any later version.
 *
 * Haveno is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE. See the GNU Affero General Public
 * License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with Haveno. If not, see <http://www.gnu.org/licenses/>.
 */

package haveno.desktop.main.overlays.windows;

import haveno.core.locale.Res;
import haveno.core.user.Preferences;
import haveno.desktop.components.AutoTooltipButton;
import haveno.desktop.main.overlays.Overlay;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

import static haveno.desktop.util.FormBuilder.addMultilineLabel;

public class UpdatePreferenceWindow extends Overlay<UpdatePreferenceWindow> {
    private final Preferences preferences;
    private Button enableButton, disableButton;

    public UpdatePreferenceWindow(Preferences preferences) {
        this.preferences = preferences;
        type = Type.Attention;
    }

    @Override
    public void show() {
        if (headLine == null)
            headLine = Res.get("updatePreferenceWindow.headline");

        width = 708;
        createGridPane();
        addHeadLine();
        addContent();
        addButtons();
        applyStyles();
        display();
    }

    

    private void addContent() {
        Label messageLabel = addMultilineLabel(gridPane, ++rowIndex, 
            Res.get("updatePreferenceWindow.message"), 10);
        messageLabel.setWrapText(true);
        messageLabel.getStyleClass().add("wrap-text");

        Label promptLabel = addMultilineLabel(gridPane, ++rowIndex,
            Res.get("updatePreferenceWindow.prompt"), 10);
        promptLabel.setWrapText(true);
        promptLabel.getStyleClass().add("wrap-text");

        addMultilineLabel(gridPane, ++rowIndex, 
            Res.get("updatePreferenceWindow.note"), 10);
    }

    protected void addButtons() {
        enableButton = new AutoTooltipButton(Res.get("updatePreferenceWindow.enable"));
        enableButton.setOnAction(e -> {
            preferences.setAutoCheckForUpdates(true);
            hide();
        });

        disableButton = new AutoTooltipButton(Res.get("updatePreferenceWindow.disable"));
        disableButton.setOnAction(e -> {
            preferences.setAutoCheckForUpdates(false);
            hide();
        });

        HBox buttonBox = new HBox();
        buttonBox.setSpacing(10);
        buttonBox.getChildren().addAll(enableButton, disableButton);
        GridPane.setRowIndex(buttonBox, ++rowIndex);
        GridPane.setColumnSpan(buttonBox, 2);
        GridPane.setMargin(buttonBox, new Insets(15, 0, 0, 0));
        gridPane.getChildren().add(buttonBox);

        enableButton.requestFocus();
    }
}