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

package haveno.common.app;

import java.util.List;

public final class DawnConfig {
    private DawnConfig() {}

    public static final String APP_NAME = "Haveno-dawn";
    public static final String NETWORK = "D";
    public static final String SUPPORT = "https://smp8.simplex.im/g#GtV1d5nAkJ3GGu9AeQidxVC0qIeRDCwpftPOx55_35k";
    public static final String RELEASES = "https://api.github.com/repos/dawn-collective/haveno-dawn/releases";

    public static final double MAKER_FEE = 0.0;
    public static final double TAKER_FEE = 0.004;
    public static final double MIN_TRADE_XMR = 0.02;
    public static final double MIN_DEPOSIT_XMR = 0.02;
    public static final double MIN_DEPOSIT_PCT = 0.05;
    public static final int ARBITRATOR_ACK_SECONDS = 90;

    public static final List<String> ADMIN_KEYS = List.of(
            "038154884362237c5efceed1b559c340add1c8b527bbd832d2f07f317108e7fc84",
            "023114de0484a55861c53edaca6667ea9f489954bfeaa6c5feb78ac9fdc028ca86",
            "03eb5a83bc55a1e699ae61000bb4db38f69bea13cb82c63b95b93a8c6756faf182");
    public static final List<String> ARBITRATOR_KEYS = List.of(
            "0226b1130832b1c447d1cedfa0a0463c0a24748b0de5a01e5ae3cabd2fff25c6ae",
            "039869c0b2b8e0da59c68b88264eee1de397e4f2aa75dcbc095a38a52836ac06e4",
            "03916d0a711102b1b354e55be998512ca83f11671ef27b1148ec28554c84c5db83",
            "02774b0ded6d2150ed8d9a5eb37923e62c39ceb39e56d39942e4d624d3d427c05f",
            "03a458e49b6188ab996f8bf8853a2e7e429b8978234e88c79645f1f02411a2c0ff");
}
