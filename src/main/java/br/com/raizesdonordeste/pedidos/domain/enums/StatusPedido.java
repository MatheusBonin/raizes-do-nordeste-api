package br.com.raizesdonordeste.pedidos.domain.enums;

public enum StatusPedido {
    CRIADO,
    CONFIRMADO,
    EM_PREPARO,
    PRONTO,
    ENTREGUE,
    CANCELADO;

    public boolean permiteTrocarStatusPara(StatusPedido novoStatus) {
        if (novoStatus == null) {
            return false;
        }
        if (this == CRIADO) {
            return novoStatus == CONFIRMADO || novoStatus == CANCELADO;
        }
        if (this == CONFIRMADO) {
            return novoStatus == EM_PREPARO || novoStatus == CANCELADO;
        }
        if (this == EM_PREPARO) {
            return novoStatus == PRONTO || novoStatus == CANCELADO;
        }
        if (this == PRONTO) {
            return novoStatus == ENTREGUE;
        }
        return false;
    }
}