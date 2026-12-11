package cl.duoc.AmericanExpress.model;

public class Paquete extends Encomienda implements IProteccionEspecial
{
    private int peso;
    private boolean fragilidad;

    public Paquete(int id, String codigo, String destino, Nave nave, String estado, String peligrosidadDestino, int aniosLuzFueraGalaxia, int peso, boolean fragilidad)
    {
        super(id, codigo, destino, nave, estado, peligrosidadDestino, aniosLuzFueraGalaxia);
        this.peso = peso;
        this.fragilidad = fragilidad;
    }

    public Paquete()
    {

    }

    public int getPeso() {return peso;}
    public void setPeso(int peso)
    {
        if(peso <= 0 || peso > 5)
        {
            throw new IllegalArgumentException("El peso del paquete no debe ser igual o menor a 0 o ser mayor a 5");
        }
        this.peso = peso;
    }

    public boolean isFragilidad() {return fragilidad;}
    public void setFragilidad(boolean fragilidad)
    {
        this.fragilidad = fragilidad;
    }

    @Override
    public String getTipo()
    {
        return "Paquete";
    }

    @Override
    public int calcularCostoEnvio()
    {
        //costo inicial paquete + años luz dentro de la galaxia
        int costo = 2000 + 50000;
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
        if(getPeso() >= 1)
            costo+= getPeso() * 1000;
        return costo;
    }

    @Override
    public boolean requiereProteccionEspecial()
    {
        if(fragilidad)
            return true;
        else
            return false;
    }
}
