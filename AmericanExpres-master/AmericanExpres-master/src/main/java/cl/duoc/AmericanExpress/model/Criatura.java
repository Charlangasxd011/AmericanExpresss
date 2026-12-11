package cl.duoc.AmericanExpress.model;

public class Criatura extends Encomienda implements IProteccionEspecial
{
    private int cantidadCriatura;
    private String tipoCriatura;
    private boolean hostilidadCriatura;

    public Criatura(int id, String codigo, String destino, Nave nave, String estado, String peligrosidadDestino, int aniosLuzFueraGalaxia, int cantidadCriatura, String tipoCriatura, boolean hostilidadCriatura)
    {
        super(id, codigo, destino, nave, estado, peligrosidadDestino, aniosLuzFueraGalaxia);
        setCantidadCriatura(cantidadCriatura);
        setTipoCriatura(tipoCriatura);
        this.hostilidadCriatura = hostilidadCriatura;
    }

    public Criatura()
    {

    }

    public int getCantidadCriatura() {return cantidadCriatura;}
    public void setCantidadCriatura(int cantidadCriatura)
    {
        if(cantidadCriatura <= 0 || cantidadCriatura > 5)
        {
            throw new IllegalArgumentException("La cantidad de criaturas no puede ser 0 o ser mayor a 5");
        }
        this.cantidadCriatura = cantidadCriatura;
    }

    public String getTipoCriatura() {return tipoCriatura;}
    public void setTipoCriatura(String tipoCriatura)
    {
        if (tipoCriatura == null || tipoCriatura.isBlank()) {
            throw new IllegalArgumentException("El tipo de criatura no puede estar vacío.");
        }
        this.tipoCriatura = tipoCriatura;
    }

    public boolean getHostilidadCriatura() {return hostilidadCriatura;}
    public void setHostilidadCriatura(boolean hostilidadCriatura)
    {
        this.hostilidadCriatura = hostilidadCriatura;
    }

    @Override
    public String getTipo()
    {
        return "Criatura";
    }

    @Override
    public int calcularCostoEnvio()
    {
        //costo inicial años luz dentro de la galaxia
        int costo = 50000;
        //costo por peligrosidad del planeta
        if(getPeligrosidadDestino().compareToIgnoreCase("Hostil") == 0)
            costo += 40000;
        if(getPeligrosidadDestino().compareToIgnoreCase("Neutral") == 0)
            costo += 15000;
        if(getPeligrosidadDestino().compareToIgnoreCase("Pacifico") == 0)
            costo += 15000;
        //costo por uso de escudo y armas de nave
        if(getNave().isTieneEscudo() && getPeligrosidadDestino().compareToIgnoreCase("Pacifico") != 0)
            costo += 5000;
        if(getNave().isTieneArmas() && getPeligrosidadDestino().compareToIgnoreCase("Pacifico") != 0)
            costo += 10000;
        //costo por distancia
        if(getAniosLuzFueraGalaxia() >= 1)
            costo += getAniosLuzFueraGalaxia() * 1000;
        //costo de clase hija
        if(getCantidadCriatura() >= 1)
            costo += getCantidadCriatura() * 3000;
        if(getHostilidadCriatura())
            costo+= getCantidadCriatura() * 1500;

        return costo;
    }

    @Override
    public boolean requiereProteccionEspecial()
    {
        if(hostilidadCriatura)
            return true;
        else
            return false;
    }
}
