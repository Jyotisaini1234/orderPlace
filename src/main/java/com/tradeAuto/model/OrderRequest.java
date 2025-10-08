package com.tradeAuto.model;
import com.fasterxml.jackson.annotation.JsonProperty;


public class OrderRequest {
    
    @JsonProperty("clientcode")
    private String clientcode;
    
    @JsonProperty("exchange")
    private String exchange;
    
    @JsonProperty("symboltoken")
    private Integer symboltoken;
    
    @JsonProperty("buyorsell")
    private String buyorsell;
    
    @JsonProperty("ordertype")
    private String ordertype;
    
    @JsonProperty("producttype")
    private String producttype;
    
    @JsonProperty("orderduration")
    private String orderduration;
    
    @JsonProperty("price")
    private Double price;
    
    @JsonProperty("triggerprice")
    private Double triggerprice;
    
    @JsonProperty("quantityinlot")
    private Integer quantityinlot;
    
    @JsonProperty("disclosedquantity")
    private Integer disclosedquantity;
    
    @JsonProperty("amoorder")
    private String amoorder;
    
    @JsonProperty("goodtilldate")
    private String goodtilldate;
    
    @JsonProperty("algoid")
    private String algoid;
    
    @JsonProperty("tag")
    private String tag;
    
    @JsonProperty("participantcode")
    private String participantcode;

    // Default Constructor
    public OrderRequest() {}

    // Getters and Setters
    public String getClientcode() {
        return clientcode;
    }

    public void setClientcode(String clientcode) {
        this.clientcode = clientcode;
    }

    public String getExchange() {
        return exchange;
    }

    public void setExchange(String exchange) {
        this.exchange = exchange;
    }

    public Integer getSymboltoken() {
        return symboltoken;
    }

    public void setSymboltoken(Integer symboltoken) {
        this.symboltoken = symboltoken;
    }

    public String getBuyorsell() {
        return buyorsell;
    }

    public void setBuyorsell(String buyorsell) {
        this.buyorsell = buyorsell;
    }

    public String getOrdertype() {
        return ordertype;
    }

    public void setOrdertype(String ordertype) {
        this.ordertype = ordertype;
    }

    public String getProducttype() {
        return producttype;
    }

    public void setProducttype(String producttype) {
        this.producttype = producttype;
    }

    public String getOrderduration() {
        return orderduration;
    }

    public void setOrderduration(String orderduration) {
        this.orderduration = orderduration;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Double getTriggerprice() {
        return triggerprice;
    }

    public void setTriggerprice(Double triggerprice) {
        this.triggerprice = triggerprice;
    }

    public Integer getQuantityinlot() {
        return quantityinlot;
    }

    public void setQuantityinlot(Integer quantityinlot) {
        this.quantityinlot = quantityinlot;
    }

    public Integer getDisclosedquantity() {
        return disclosedquantity;
    }

    public void setDisclosedquantity(Integer disclosedquantity) {
        this.disclosedquantity = disclosedquantity;
    }

    public String getAmoorder() {
        return amoorder;
    }

    public void setAmoorder(String amoorder) {
        this.amoorder = amoorder;
    }

    public String getGoodtilldate() {
        return goodtilldate;
    }

    public void setGoodtilldate(String goodtilldate) {
        this.goodtilldate = goodtilldate;
    }

    public String getAlgoid() {
        return algoid;
    }

    public void setAlgoid(String algoid) {
        this.algoid = algoid;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public String getParticipantcode() {
        return participantcode;
    }

    public void setParticipantcode(String participantcode) {
        this.participantcode = participantcode;
    }

    public OrderRequest clone() {
        OrderRequest cloned = new OrderRequest();
        cloned.setClientcode(this.clientcode);
        cloned.setExchange(this.exchange);
        cloned.setSymboltoken(this.symboltoken);
        cloned.setBuyorsell(this.buyorsell);
        cloned.setOrdertype(this.ordertype);
        cloned.setProducttype(this.producttype);
        cloned.setOrderduration(this.orderduration);
        cloned.setPrice(this.price);
        cloned.setTriggerprice(this.triggerprice);
        cloned.setQuantityinlot(this.quantityinlot);
        cloned.setDisclosedquantity(this.disclosedquantity);
        cloned.setAmoorder(this.amoorder);
        cloned.setGoodtilldate(this.goodtilldate);
        cloned.setAlgoid(this.algoid);
        cloned.setTag(this.tag);
        cloned.setParticipantcode(this.participantcode);
        return cloned;
    }

    @Override
    public String toString() {
        return "OrderRequest{" +
                "clientcode='" + clientcode + '\'' +
                ", exchange='" + exchange + '\'' +
                ", symboltoken=" + symboltoken +
                ", buyorsell='" + buyorsell + '\'' +
                ", ordertype='" + ordertype + '\'' +
                ", price=" + price +
                ", quantityinlot=" + quantityinlot +
                '}';
    }
}