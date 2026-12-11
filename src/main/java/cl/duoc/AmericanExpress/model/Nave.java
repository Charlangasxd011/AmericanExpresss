package cl.duoc.AmericanExpress.model;

public class Nave
{
    private int tipoNave;
    private String nombreNave;
    private String nombreCapitan;
    private int tonelaje;
    private boolean tieneEscudo;
    private boolean tieneArmas;

    public Nave(int tipoNave, String nombreNave, String nombreCapitan, int tonelaje, boolean tieneEscudo, boolean tieneArmas)
    {
        setTipoNave(tipoNave);
        setNombreNave(nombreNave);
        setNombreCapitan(nombreCapitan);
        setTonelaje(tonelaje);
        this.tieneEscudo = tieneEscudo;
        this.tieneArmas = tieneArmas;
    }

    public int getTipoNave() {return tipoNave;}
    public void setTipoNave(int tipoNave)
    {
        if (tipoNave != 1 && tipoNave != 2)
        {
            throw new IllegalArgumentException("El tipo de nave debe ser 1 o 2");
        }
        this.tipoNave = tipoNave;
    }

    public String getNombreNave() {return nombreNave;}
    public void setNombreNave(String nombreNave)
    {
        if (nombreNave == null || nombreNave.isBlank()) {
            throw new IllegalArgumentException("El nombre de la nave no puede estar vacío.");
        }
        this.nombreNave = nombreNave;
    }

    public String getNombreCapitan() {return nombreCapitan;}
    public void setNombreCapitan(String nombreCapitan)
    {
        if (nombreCapitan == null || nombreCapitan.isBlank()) {
            throw new IllegalArgumentException("El nombre del capitán no puede estar vacío.");
        }
        this.nombreCapitan = nombreCapitan;
    }

    public int getTonelaje() {return tonelaje;}
    public void setTonelaje(int tonelaje)
    {
        if(tipoNave == 1 && tonelaje != 50 || tipoNave == 2 && tonelaje != 25)
        {
            throw new IllegalArgumentException("El tonelaje de nave 1 (debe ser 50) y el tonelaje para nave 2 (debe ser 25)");
        }
        this.tonelaje = tonelaje;
    }

    public boolean isTieneEscudo() {return tieneEscudo;}
    public void setTieneEscudo(boolean tieneEscudo)
    {
        this.tieneEscudo = tieneEscudo;
    }

    public boolean isTieneArmas() {return tieneArmas;}
    public void setTieneArmas(boolean tieneArmas)
    {
        this.tieneArmas = tieneArmas;
    }
}
