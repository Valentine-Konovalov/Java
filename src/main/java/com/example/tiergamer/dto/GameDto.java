package com.example.tiergamer.dto;

public class GameDto {
    private Long id;
    private Long igdbId;
    private String title;
    private String genre;
    private String platform;
    private Integer releaseYear;
    private String coverUrl;
    private String igdbUrl;

    public GameDto() {}

    public GameDto(Long id, Long igdbId, String title, String genre, String platform, Integer releaseYear, String coverUrl, String igdbUrl) {
        this.id = id;
        this.igdbId = igdbId;
        this.title = title;
        this.genre = genre;
        this.platform = platform;
        this.releaseYear = releaseYear;
        this.coverUrl = coverUrl;
        this.igdbUrl = igdbUrl;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getIgdbId() { return igdbId; }
    public void setIgdbId(Long igdbId) { this.igdbId = igdbId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }
    public Integer getReleaseYear() { return releaseYear; }
    public void setReleaseYear(Integer releaseYear) { this.releaseYear = releaseYear; }
    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }
    public String getIgdbUrl() { return igdbUrl; }
    public void setIgdbUrl(String igdbUrl) { this.igdbUrl = igdbUrl; }
}
