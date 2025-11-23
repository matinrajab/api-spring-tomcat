package com.matin.api_spring_tomcat.model;

public class RefJnsNotif {
	private Long kdJnsNotif;
	private String ket;
	
	public RefJnsNotif(Long kdJnsNotif, String ket) {
		this.kdJnsNotif = kdJnsNotif;
		this.ket = ket;
	}
	
	public void setKdJnsNotif(Long kdJnsNotif) {
		this.kdJnsNotif = kdJnsNotif;
	}
	
	public Long getKdJnsNotif() {
		return kdJnsNotif;
	}
	
	public void setKet(String ket) {
		this.ket = ket;
	}
	
	public String getKet() {
		return ket;
	}
}
