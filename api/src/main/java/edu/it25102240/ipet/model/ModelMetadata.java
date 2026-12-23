package edu.it25102240.ipet.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ModelMetadata(
    String version,
    double threshold,
    double accuracy,
    @JsonProperty("roc_auc") double rocAuc,
    @JsonProperty("cat_recall") double catRecall,
    @JsonProperty("macro_f1") double macroF1
) {
}
