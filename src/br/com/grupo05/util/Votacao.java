package br.com.grupo05.util;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

import br.com.grupo05.model.Candidato;
import br.com.grupo05.model.Eleitor;;

public interface Votacao extends Remote{

	public List<Candidato> getCandidatos() throws RemoteException ;
	public boolean setVoto(Eleitor eleitor, Candidato candidato) throws RemoteException;
	public String getResultadoVotacao() throws RemoteException;
	public boolean isEleitor(Eleitor eleitor) throws RemoteException;
	
}
