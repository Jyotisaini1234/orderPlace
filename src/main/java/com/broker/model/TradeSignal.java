package com.broker.model;

public class TradeSignal {
    private String masterClient;
    private String exchange;
    private String symboltoken;
    private String buyorsell;
    private String ordertype;
    private String producttype;
    private String orderduration;
    private String price;
    private String triggerprice;
    private String quantity;
    private String disclosedquantity;
    private String amoorder;
    private String goodtilldate;

    // Getters and Setters
    public String getMasterClient() { return masterClient; }
    public void setMasterClient(String masterClient) { this.masterClient = masterClient; }
    public String getExchange() { return exchange; }
    public void setExchange(String exchange) { this.exchange = exchange; }
    public String getSymboltoken() { return symboltoken; }
    public void setSymboltoken(String symboltoken) { this.symboltoken = symboltoken; }
    public String getBuyorsell() { return buyorsell; }
    public void setBuyorsell(String buyorsell) { this.buyorsell = buyorsell; }
    public String getOrdertype() { return ordertype; }
    public void setOrdertype(String ordertype) { this.ordertype = ordertype; }
    public String getProducttype() { return producttype; }
    public void setProducttype(String producttype) { this.producttype = producttype; }
    public String getOrderduration() { return orderduration; }
    public void setOrderduration(String orderduration) { this.orderduration = orderduration; }
    public String getPrice() { return price; }
    public void setPrice(String price) { this.price = price; }
    public String getTriggerprice() { return triggerprice; }
    public void setTriggerprice(String triggerprice) { this.triggerprice = triggerprice; }
    public String getQuantity() { return quantity; }
    public void setQuantity(String quantityinlot) { this.quantity = quantityinlot; }
    public String getDisclosedquantity() { return disclosedquantity; }
    public void setDisclosedquantity(String disclosedquantity) { this.disclosedquantity = disclosedquantity; }
    public String getAmoorder() { return amoorder; }
    public void setAmoorder(String amoorder) { this.amoorder = amoorder; }
    public String getGoodtilldate() { return goodtilldate; }
    public void setGoodtilldate(String goodtilldate) { this.goodtilldate = goodtilldate; }
}
