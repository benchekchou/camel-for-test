# testForCamel — Guide d’utilisation

## Aperçu
- **Stack** : Spring Boot 3, Apache Camel 4.17 (route fichier -> fichier), JobRunr 8.4 (planification/queue en mémoire).
- **Objectif** : lire `input/in.txt` et écrire son contenu dans `output/out.txt` via une route Camel déclenchée par un job asynchrone JobRunr.

## Architecture rapide
- `Application.java` : démarrage Spring Boot.
- `camel/FileCopyRoute.java` : route Camel `direct:runFileJob` qui lit `input/in.txt`, convertit en texte, log la taille et écrit `output/out.txt`.
- `jobs/FileProcessingJob.java` : méthode JobRunr qui envoie un message sur l’endpoint `direct:runFileJob`.
- `jobs/JobSchedulerConfig.java` : enfile le job une fois au démarrage (`jobScheduler.enqueue(job::processFile)`).
- `application.yml` / `application.properties` : config Camel + JobRunr + chemins `app.input-dir` / `app.output-dir`.

## Démarrer le projet
```bash
# 1) Préparer les dossiers et un fichier d’entrée
mkdir -p input output
echo "Bonjour Camel + JobRunr" > input/in.txt

# 2) Lancer l’application
./mvnw spring-boot:run
```
Résultat attendu : `output/out.txt` est créé avec le contenu de `input/in.txt`.  
Les logs Camel indiquent la lecture et l’écriture.

## Utiliser JobRunr
- Dashboard : http://localhost:8000 (activé par la conf).  
  - Onglet *Dashboard* : vue des jobs en cours/échoués.
  - Onglet *Recurring* : planifier des jobs récurrents.
- Enfiler un job manuellement (exemples) :
  - Depuis un contrôleur ou un runner : `BackgroundJob.enqueue(() -> fileProcessingJob.processFile());`
  - Récurrent chaque minute :  
    `BackgroundJob.scheduleRecurrently("file-copy", Cron.everyMinute(), () -> fileProcessingJob.processFile());`
- API REST pour déclencher une copie paramétrable (ajoutée) :  
  `POST /api/jobs/copy-file` avec JSON :
  ```json
  {
    "sourceDir": "input",
    "sourceFileName": "in.txt",
    "targetDir": "output",
    "targetFileName": "out.txt"
  }
  ```
  Réponse : `{ "jobId": "<uuid>" }`. Les champs sont optionnels et ont des valeurs par défaut.
- Stockage : in-memory (perdu au redémarrage). Pour persister, remplacer par un `StorageProvider` SQL fourni par JobRunr.

## Points de configuration clés
- `app.input-dir`, `app.output-dir` (YAML) : dossiers d’I/O.
- `jobrunr.database.type=mem` : active le storage en mémoire auto-configuré.
- `jobrunr.dashboard.port=8000` : port du dashboard.
- `camel.springboot.main-run-controller=true` : laisse Camel bloquer le thread principal (graceful shutdown).

## Dépannage rapide
- **Aucun fichier produit** : vérifier `input/in.txt` existe, droits en écriture sur `output/`.
- **JobRunr perd les jobs au restart** : utiliser un storage SQL au lieu du mode mémoire.
- **Conflits de beans JobRunr** : ne pas déclarer de `JobScheduler` ou `StorageProvider` en double avec l’auto-config.

## Pour aller plus loin
- Ajouter un filtre Camel (validation JSON, XML, etc.) avant l’écriture.
- Passer le job en récurrent (CRON) pour surveiller un flux continu.
- Exposer un endpoint REST qui enfile un job sur demande.
