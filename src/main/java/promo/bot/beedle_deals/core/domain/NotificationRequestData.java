package promo.bot.beedle_deals.core.domain;

public class NotificationRequestData {
  private String productName;
  private String rawCategory;
  private String platform;
  private String affiliateUrl;
  private String imageUrl;
  private Integer priceInCents;
  private Integer discountPercent;
  private String externalGroupId;
  private String externalId;

  public NotificationRequestData(String productName, String rawCategory, String platform, String affiliateUrl,
      String imageUrl, Integer priceInCents, Integer discountPercent, String externalGroupId) {
    this.productName = productName;
    this.rawCategory = rawCategory;
    this.platform = platform;
    this.affiliateUrl = affiliateUrl;
    this.imageUrl = imageUrl;
    this.priceInCents = priceInCents;
    this.discountPercent = discountPercent;
    this.externalGroupId = externalGroupId;
  }

  public NotificationRequestData() {
  }

  public String getProductName() {
    return productName;
  }

  public void setProductName(String productName) {
    this.productName = productName;
  }

  public String getRawCategory() {
    return rawCategory;
  }

  public void setRawCategory(String rawCategory) {
    this.rawCategory = rawCategory;
  }

  public String getPlatform() {
    return platform;
  }

  public void setPlatform(String platform) {
    this.platform = platform;
  }

  public String getAffiliateUrl() {
    return affiliateUrl;
  }

  public void setAffiliateUrl(String affiliateUrl) {
    this.affiliateUrl = affiliateUrl;
  }

  public String getImageUrl() {
    return imageUrl;
  }

  public void setImageUrl(String imageUrl) {
    this.imageUrl = imageUrl;
  }

  public Integer getPriceInCents() {
    return priceInCents;
  }

  public void setPriceInCents(Integer priceInCents) {
    this.priceInCents = priceInCents;
  }

  public Integer getDiscountPercent() {
    return discountPercent;
  }

  public void setDiscountPercent(Integer discountPercent) {
    this.discountPercent = discountPercent;
  }

  public String getExternalGroupId() {
    return externalGroupId;
  }

  public void setExternalGroupId(String externalGroupId) {
    this.externalGroupId = externalGroupId;
  }

  public String getExternalId() {
    return externalId;
  }

  public void setExternalId(String externalId) {
    this.externalId = externalId;
  }
}
