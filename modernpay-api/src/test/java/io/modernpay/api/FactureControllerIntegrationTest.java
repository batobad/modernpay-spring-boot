package io.modernpay.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
public class FactureControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void doitCreerEtPayerUneFactureAvecWaveDeBoutEnBout() throws Exception {
        String creationJson = """
                {
                  "reference": "FAC-2026-901",
                  "montant": 10000,
                  "devise": "XOF"
                }
                """;

        mockMvc.perform(post("/api/v1/factures")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(creationJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("EMISE"));

        String paiementJson = """
                {
                  "canal": "MOBILE_MONEY",
                  "operateur": "WAVE",
                  "numeroTelephone": "+221770000000",
                  "soldeDisponible": 15000
                }
                """;

        mockMvc.perform(post("/api/v1/factures/FAC-2026-901/paiements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(paiementJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("PAYEE"))
                .andExpect(jsonPath("$.frais").value(100))
                .andExpect(jsonPath("$.totalDebite").value(10100));
    }

    @Test
    void doitRetourner402SiSoldeInsuffisantPuis409SiNouvelleTentative() throws Exception {
        String creationJson = """
                {
                  "reference": "FAC-2026-902",
                  "montant": 50000,
                  "devise": "XOF"
                }
                """;

        mockMvc.perform(post("/api/v1/factures")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(creationJson))
                .andExpect(status().isCreated());

        String paiementInsuffisant = """
                {
                  "canal": "MOBILE_MONEY",
                  "operateur": "ORANGE_MONEY",
                  "numeroTelephone": "+221780000000",
                  "soldeDisponible": 50500
                }
                """;

        // 1re tentative -> 402 Payment Required
        mockMvc.perform(post("/api/v1/factures/FAC-2026-902/paiements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(paiementInsuffisant))
                .andExpect(status().isPaymentRequired())
                .andExpect(jsonPath("$.erreur").value("SOLDE_INSUFFISANT"))
                .andExpect(jsonPath("$.requis").value(50750));

        // 2e tentative sur facture déjà Echouee -> 409 Conflict
        mockMvc.perform(post("/api/v1/factures/FAC-2026-902/paiements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(paiementInsuffisant))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erreur").value("FACTURE_NON_PAYABLE"))
                .andExpect(jsonPath("$.statutActuel").value("Echouee"));
    }
}
