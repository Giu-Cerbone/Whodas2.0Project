package it.whodas.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Campo di anagrafici riconosciuto nel documento importato. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ExtractedFieldDto {
    private String key;
    private String label;
    private String rawValue;
    private String normalizedValue;
    private double confidence;
    private String source;

    public ExtractedFieldDto() {}

    public ExtractedFieldDto(String key, String label, String rawValue, String normalizedValue, double confidence, String source) {
        this.key = key;
        this.label = label;
        this.rawValue = rawValue;
        this.normalizedValue = normalizedValue;
        this.confidence = confidence;
        this.source = source;
    }

    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public String getRawValue() { return rawValue; }
    public void setRawValue(String rawValue) { this.rawValue = rawValue; }
    public String getNormalizedValue() { return normalizedValue; }
    public void setNormalizedValue(String normalizedValue) { this.normalizedValue = normalizedValue; }
    public double getConfidence() { return confidence; }
    public void setConfidence(double confidence) { this.confidence = confidence; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
}