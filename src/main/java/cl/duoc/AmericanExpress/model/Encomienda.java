package cl.duoc.AmericanExpress.model;

public abstract class Encomienda
{
    //Atributos
    private int id;
    private String codigo;
    private String destino;
    private Nave nave;
    private String estado;
    private String peligrosidadDestino;
    private int aniosLuzFueraGalaxia;
    private boolean activarEscudo;
    private boolean activarArmas;
    private String nombreNaveEnvio;
    private String nombreCapitanEnvio;
    //Constructor con los atributos de la clase madre
    public Encomienda(int id, String codigo, String destino, Nave nave, String estado, String peligrosidadDestino, int aniosLuzFueraGalaxia)
    {
        setId(id);
        setCodigo(codigo);
        setDestino(destino);
        setNave(nave);
        setEstado(estado);
        setPeligrosidadDestino(peligrosidadDestino);
        setAniosLuzFueraGalaxia(aniosLuzFueraGalaxia);
    }

    //Constructor vacio
    public Encomienda()
    {

    }
    public boolean isActivarEscudo()
    {
        return activarEscudo;
    }

    public void setActivarEscudo(boolean activarEscudo)
    {
        this.activarEscudo = activarEscudo;
    }

    public boolean isActivarArmas()
    {
        return activarArmas;
    }

    public void setActivarArmas(boolean activarArmas)
    {
        this.activarArmas = activarArmas;
    }
    public String getNombreNaveEnvio()
    {
        return nombreNaveEnvio;
    }

    public void setNombreNaveEnvio(String nombreNaveEnvio)
    {
        if(nombreNaveEnvio == null || nombreNaveEnvio.isBlank())
        {
            throw new IllegalArgumentException("El nombre de la nave no puede estar vacío.");
        }
        this.nombreNaveEnvio = nombreNaveEnvio;
    }

    public String getNombreCapitanEnvio()
    {
        return nombreCapitanEnvio;
    }

    public void setNombreCapitanEnvio(String nombreCapitanEnvio)
    {
        if(nombreCapitanEnvio == null || nombreCapitanEnvio.isBlank())
        {
            throw new IllegalArgumentException("El nombre del capitán no puede estar vacío.");
        }
        this.nombreCapitanEnvio = nombreCapitanEnvio;
    }
    public int getId() {return id;}
    public void setId(int id)
    {
        if (id < 0)
        {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() {return codigo;}
    public void setCodigo(String codigo)
    {
        if (codigo == null || codigo.isBlank())
        {
            throw new IllegalArgumentException("El código de la encomienda no puede estar vacío.");
        }
        this.codigo = codigo;
    }

    public String getDestino() {return destino;}
    public void setDestino(String destino)
    {
        if (destino == null || destino.isBlank())
        {
            throw new IllegalArgumentException("El destino de la encomienda no puede estar vacío.");
        }
        this.destino = destino;
    }

    public Nave getNave() {return nave;}
    public void setNave(Nave nave)
    {
        if (nave == null)
        {
            throw new IllegalArgumentException("La nave no puede ser nula.");
        }
        this.nave = nave;
    }

    public String getEstado() {return estado;}
    public void setEstado(String estado)
    {
        if (estado == null || estado.isBlank() || estado.compareToIgnoreCase("Recibido") != 0 &&
                estado.compareToIgnoreCase("En orbita") != 0 && estado.compareToIgnoreCase("Entregado") != 0)
        {
            throw new IllegalArgumentException("El estado de la encomienda no puede estar vacío y debe ser una de las opciones disponibles (Recibido, En orbita, Entregado).");
        }
        this.estado = estado;
    }

    public String getPeligrosidadDestino() {return peligrosidadDestino;}
    public void setPeligrosidadDestino(String peligrosidadDestino)
    {
        if (peligrosidadDestino == null || peligrosidadDestino.isBlank() ||
                        peligrosidadDestino.compareToIgnoreCase("Hostil") != 0 &&
                        peligrosidadDestino.compareToIgnoreCase("Neutral") != 0 &&
                        peligrosidadDestino.compareToIgnoreCase("Pacifico") != 0)
        {
            throw new IllegalArgumentException("La peligrosidad del destino no puede estar vacía y debe ser una de las opciones disponibles (Hostil, Neutral, Pacifico).");
        }
        this.peligrosidadDestino = peligrosidadDestino;
    }

    public int getAniosLuzFueraGalaxia() {return aniosLuzFueraGalaxia;}
    public void setAniosLuzFueraGalaxia(int aniosLuzFueraGalaxia)
    {
        if (aniosLuzFueraGalaxia < 0)
        {
            throw new IllegalArgumentException("Los años luz no pueden negativos (0 o mayor a 0).");
        }
        this.aniosLuzFueraGalaxia = aniosLuzFueraGalaxia;
    }
    public abstract String getTipo();
    public abstract int calcularCostoEnvio();
}
