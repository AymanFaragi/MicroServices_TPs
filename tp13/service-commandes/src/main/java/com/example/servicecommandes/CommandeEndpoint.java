package com.example.servicecommandes;

import com.example.commandes.CreerCommandeRequest;
import com.example.commandes.CreerCommandeResponse;
import com.example.commandes.GetCommandeRequest;
import com.example.commandes.GetCommandeResponse;
import com.example.commandes.LancerImportRequest;
import com.example.commandes.LancerImportResponse;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

@Endpoint
public class CommandeEndpoint {

    private static final String NS = "http://example.com/commandes";

    private final CommandeService service;
    private final JobLauncher jobLauncher;
    private final Job importJob;

    public CommandeEndpoint(CommandeService service, JobLauncher jobLauncher, Job importJob) {
        this.service = service;
        this.jobLauncher = jobLauncher;
        this.importJob = importJob;
    }

    @PayloadRoot(namespace = NS, localPart = "getCommandeRequest")
    @ResponsePayload
    public GetCommandeResponse getCommande(@RequestPayload GetCommandeRequest requete) {
        return service.chercher(requete.getId());
    }

    @PayloadRoot(namespace = NS, localPart = "creerCommandeRequest")
    @ResponsePayload
    public CreerCommandeResponse creerCommande(@RequestPayload CreerCommandeRequest requete) {
        return service.creer(requete);
    }

    @PayloadRoot(namespace = NS, localPart = "lancerImportRequest")
    @ResponsePayload
    public LancerImportResponse lancerImport(@RequestPayload LancerImportRequest requete) throws Exception {
        JobExecution execution = jobLauncher.run(importJob, new JobParametersBuilder()
                .addLong("horodatage", System.currentTimeMillis())
                .toJobParameters());
        StepExecution etape = execution.getStepExecutions().iterator().next();
        LancerImportResponse reponse = new LancerImportResponse();
        reponse.setStatut(execution.getStatus().name());
        reponse.setLues(etape.getReadCount());
        reponse.setEnregistrees(etape.getWriteCount());
        reponse.setRejetees(etape.getFilterCount());
        reponse.setIgnorees(etape.getSkipCount());
        return reponse;
    }
}
