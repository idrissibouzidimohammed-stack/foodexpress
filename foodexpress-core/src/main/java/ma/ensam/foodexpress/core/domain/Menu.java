package ma.ensam.foodexpress.core.domain;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "menus")
public class Menu extends Article {
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "menu_plats",
            joinColumns = @JoinColumn(name = "menu_id"),
            inverseJoinColumns = @JoinColumn(name = "plat_id"))
    private Set<Plat> includedPlats = new HashSet<>();

    public Set<Plat> getIncludedPlats() { return includedPlats; }
    public void setIncludedPlats(Set<Plat> includedPlats) { this.includedPlats = includedPlats; }
}
