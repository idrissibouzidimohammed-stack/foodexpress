package ma.ensam.foodexpress.core.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "boissons")
public class Boisson extends Article {
    private int volumeMl;
    private boolean cold = true;

    public int getVolumeMl() { return volumeMl; }
    public void setVolumeMl(int volumeMl) { this.volumeMl = volumeMl; }
    public boolean isCold() { return cold; }
    public void setCold(boolean cold) { this.cold = cold; }
}
