package entity;

public class ViTriKe {
    private String ma;
    private String hang;
    private String cot;

    public ViTriKe() {}
    public ViTriKe(String ma, String hang, String cot) {
        this.ma = ma;
        this.hang = hang;
        this.cot = cot;
    }
    public String getMa() { return ma; }
    public void setMa(String ma) { this.ma = ma; }
    public String getHang() { return hang; }
    public void setHang(String hang) { this.hang = hang; }
    public String getCot() { return cot; }
    public void setCot(String cot) { this.cot = cot; }

    @Override
    public String toString() {
        return hang + "-" + cot;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ViTriKe viTriKe = (ViTriKe) obj;
        return ma != null && ma.equals(viTriKe.ma);
    }

    @Override
    public int hashCode() {
        return ma != null ? ma.hashCode() : 0;
    }

}
