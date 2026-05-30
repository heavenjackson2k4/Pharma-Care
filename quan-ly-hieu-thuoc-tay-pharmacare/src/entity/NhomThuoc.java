package entity;

import java.util.Objects;

public class NhomThuoc {
    private String ma;
    private String tenNhomThuoc;

    public NhomThuoc() {}
    
    public NhomThuoc(String ma, String tenNhomThuoc) {
		super();
		this.ma = ma;
		this.tenNhomThuoc = tenNhomThuoc;
	}
    public String getMa() { return ma; }
    public void setMa(String ma) { this.ma = ma; }
    public String getTenNhomThuoc() { return tenNhomThuoc; }
    public void setTenNhomThuoc(String tenNhomThuoc) { this.tenNhomThuoc = tenNhomThuoc; }

	@Override
	public boolean equals(Object o) {
	    if (this == o) return true;
	    if (o == null || getClass() != o.getClass()) return false;
	    NhomThuoc that = (NhomThuoc) o;
	    return Objects.equals(ma, that.ma);
	}
	@Override
	public int hashCode() { return Objects.hash(ma); }
	
	@Override
	public String toString() {
	    return "NhomThuoc[" + "ma=" + ma + ", " + "tenNhomThuoc=" + tenNhomThuoc + "]";
	}
}