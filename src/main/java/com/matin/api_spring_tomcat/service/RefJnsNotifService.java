package com.matin.api_spring_tomcat.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.matin.api_spring_tomcat.config.GlobalException;
import com.matin.api_spring_tomcat.config.Koneksi;
import com.matin.api_spring_tomcat.config.Koneksi.QueryCode;
import com.matin.api_spring_tomcat.model.RefJnsNotif;

@Service
public class RefJnsNotifService {
	
	private final String dsName = "jdbc/DBMobile";
	
	public List<RefJnsNotif> getAll() throws GlobalException{
		Koneksi con = new Koneksi(dsName);
		List<RefJnsNotif> ref = new ArrayList<RefJnsNotif>();
		
		try {
			con.initQuery("EXEC usp_coba_mmr_get_ref_jns_notif", QueryCode.CALL_SELECT);
			con.runQuery();
			
			while(con.nextResult()) {
				ref.add(new RefJnsNotif(con.getLong("KdJnsNotif"), con.getString("Ket")));
			}
		} finally {
			con.close();
		}
		
		return ref;
	}
	
	public void add(RefJnsNotif ref) throws GlobalException{
		Koneksi con = new Koneksi(dsName);
		
		try {
			con.initQuery("EXEC usp_coba_mmr_insert_ref_jns_notif ?", QueryCode.CALL_UPDATE);
			con.setString(1, ref.getKet());
			con.runQuery();
		} finally {
			con.close();
		}
	}
	
	public void update(Long id, RefJnsNotif ref) throws GlobalException{
		Koneksi con = new Koneksi(dsName);
		
		try {
			con.initQuery("EXEC usp_coba_mmr_update_ref_jns_notif ?, ?", QueryCode.CALL_UPDATE);
			con.setInt(1, id.intValue());
			con.setString(2, ref.getKet());
			con.runQuery();
		} finally {
			con.close();
		}
	}
	
	public void delete(Long id) {
		Koneksi con = new Koneksi(dsName);
		
		try {
			con.initQuery("EXEC usp_coba_mmr_delete_ref_jns_notif ?", QueryCode.CALL_UPDATE);
			con.setInt(1, id.intValue());
			con.runQuery();
		} finally {
			con.close();
		}
	}
}
