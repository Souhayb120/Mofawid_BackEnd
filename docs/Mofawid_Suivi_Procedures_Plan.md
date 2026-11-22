# MOFAWID --- Plan d'évolution : suivi des procédures

## Objectif

Faire évoluer Mofawid progressivement pour mieux refléter le travail
quotidien d'un cabinet de commissaire judiciaire au Maroc. Le besoin
prioritaire : quand l'utilisateur ouvre l'application, il doit voir ce
qui reste à faire, ce qui a été fait et ce qui doit encore être retourné
au tribunal.

**Ne pas reconstruire l'application.** Lire le code actuel avant toute
modification et ajouter les fonctionnalités une par une.

## 1. Besoin métier

Le commissaire distingue deux grandes catégories, selon son organisation
actuelle :

-   **Procédures judiciaires** : exemples cités : عرض عيني, استفسار,
    exécution familiale. Le bureau doit suivre les procédures à retirer
    du tribunal, celles déjà retirées, l'action à effectuer, l'action
    réalisée et le procès-verbal qui reste à retourner.
-   **Procédures directes** : certaines notifications, constats et
    interventions directes. Leur parcours peut être différent ; ne pas
    imposer automatiquement les étapes de retrait/retour au tribunal.

Un problème important est l'oubli : une procédure a été retirée mais n'a
pas encore été traitée, ou l'action a été effectuée mais le
procès-verbal n'a pas été retourné. Ces éléments doivent rester visibles
dans la liste des tâches actives.

Une secrétaire/assistante autorisée peut également enregistrer un
retrait, une action ou le retour d'un procès-verbal. Réutiliser
l'historique existant si possible pour savoir qui a modifié quoi et
quand.

Le commissaire a mentionné un délai de 30 jours dans certains contextes.
**Ne pas appliquer 30 jours à toutes les procédures.** Avant
d'automatiser un délai, confirmer le type de procédure, le point de
départ et la règle de calcul auprès du cabinet. Ne pas inventer de règle
juridique.

## 2. Priorités --- rester simple

### Priorité 1 : comprendre le modèle existant

Examiner notamment `Case`, `Mission`, `Observation`, `Document`, les
enums, DTO, mappers, services, repositories, controllers, sécurité,
migrations Flyway, tests et dashboard.

Déterminer si `Mission` représente déjà une procédure individuelle. Ne
pas créer une nouvelle entité si une entité existante peut être étendue
proprement.

### Priorité 2 : suivre les étapes utiles

Selon le type de procédure, les données potentiellement nécessaires sont
: - catégorie : judiciaire ou directe ; - type de procédure ; - statut
actuel ; - date de retrait du tribunal, si applicable ; - date et
résultat de l'action ou tentative, si applicable ; - date de retour du
procès-verbal, si applicable ; - personne responsable, si applicable ; -
date d'échéance, uniquement si elle est connue et validée.

N'ajouter que les champs nécessaires à la première fonctionnalité.

Les statuts suivants sont une **proposition à adapter au modèle
existant**, pas une obligation d'ajouter tous ces statuts : -
`PENDING_WITHDRAWAL` : retrait à effectuer ; - `WITHDRAWN` : procédure
retirée ; - `ACTION_PENDING` : action à effectuer ; - `ACTION_DONE` :
action ou tentative enregistrée ; - `MINUTES_TO_RETURN` : procès-verbal
à retourner ; - `COMPLETED` : étapes requises terminées.

Ne pas remplacer aveuglément les statuts existants. Une action réalisée
n'implique pas toujours que toute la procédure est terminée. Le résultat
de l'action et le statut de suivi sont deux notions différentes. Les
procédures directes peuvent avoir un parcours plus court.

### Priorité 3 : actions backend explicites

Implémenter progressivement, selon le modèle existant : - enregistrer le
retrait ; - enregistrer une action ou tentative ; - enregistrer le
retour du procès-verbal ; - terminer le suivi quand les étapes requises
sont achevées.

La couche service doit charger la procédure, vérifier les permissions et
le tenant, valider la transition, enregistrer les données et mettre à
jour le statut. Réutiliser le mécanisme d'événements/historique
existant. Ne pas placer toute la logique dans les contrôleurs ou React.

### Priorité 4 : dashboard « actions à faire »

Prioriser des listes simples : - procédures judiciaires actives ; -
procédures directes actives ; - procédures à retirer ; - procédures
retirées dont l'action reste à faire ; - actions réalisées dont le
procès-verbal doit encore être retourné ; - échéances proches ou
dépassées, uniquement si l'échéance est fiable ; - historique des
procédures terminées.

Les compteurs doivent refléter les données backend et être limités au
tenant courant. Réutiliser la pagination et les filtres existants si
disponibles.

### Priorité 5 : historique

Les procédures terminées doivent disparaître de la liste principale des
tâches actives, mais rester recherchables dans l'historique. Réutiliser
`CaseEvent`, `Observation` ou le mécanisme d'audit existant si
approprié. Ne pas créer un second historique redondant.

## 3. Contraintes techniques

-   Respecter la stack, l'architecture et les conventions actuelles de
    Mofawid.
-   Backend Java/Spring Boot, frontend React : ne pas introduire de
    nouvelle architecture.
-   Respecter le multi-tenant : un cabinet ne doit jamais accéder aux
    données d'un autre tenant.
-   Respecter les rôles et permissions actuels.
-   Continuer à utiliser les DTO, mappers, validations et migrations
    Flyway déjà employés.
-   Ajouter des tests pour les transitions de statut, les permissions,
    l'isolation tenant et les cas d'erreur importants.
-   Ne pas modifier les modules sans rapport.
-   Garder le code simple, lisible et facile à expliquer.
-   Ne pas créer de nouvelles entités/enums avant d'avoir vérifié si le
    modèle existant couvre déjà le besoin.

## 4. Ce qu'il ne faut pas faire maintenant

Ne pas commencer par un moteur de workflow configurable, des dizaines de
statuts, des notifications multicanal, une refonte générale, une
automatisation juridique des délais non validée, ou une refonte globale
des rôles/authentification. Ces sujets pourront être réévalués plus
tard.

## 5. Méthode de travail demandée à Claude Code

### Étape 1 --- audit en lecture seule

1.  Examiner backend et frontend.
2.  Lire les entités, enums, DTO, mappers, services, repositories,
    controllers et tests concernés.
3.  Examiner la sécurité, le tenant courant et les permissions.
4.  Examiner les migrations Flyway.
5.  Comprendre comment le dashboard récupère ses données.
6.  Résumer l'architecture et montrer où le besoin métier s'intègre.

**Ne modifier aucun fichier pendant cette étape.**

### Étape 2 --- plan minimal

Présenter les classes à réutiliser, les modifications nécessaires, les
éventuelles migrations, endpoints, composants frontend, tests et
questions métier non résolues. Choisir le plus petit changement utile.
Attendre l'accord avant d'implémenter.

### Étape 3 --- implémenter une fonctionnalité à la fois

Commencer par le suivi d'une procédure individuelle et les opérations
nécessaires. Ajouter migration et tests si requis. Ne pas développer
toutes les priorités d'un coup.

### Étape 4 --- dashboard et itérations

Une fois le parcours backend testé, afficher les procédures par action
requise. Après chaque étape, expliquer les fichiers modifiés, les tests
effectués et comment tester manuellement. Attendre l'accord avant de
passer à une étape plus large.

## 6. Critères d'acceptation de la première version

1.  Une procédure peut être identifiée comme judiciaire ou directe.
2.  L'utilisateur voit clairement l'action attendue.
3.  Pour les procédures qui le nécessitent, le retrait, l'action et le
    retour du procès-verbal sont suivis séparément.
4.  Une action effectuée dont le procès-verbal n'est pas retourné reste
    visible dans les tâches à faire.
5.  Une procédure terminée reste consultable dans l'historique.
6.  Les assistantes peuvent mettre à jour les étapes autorisées.
7.  Toutes les opérations respectent les permissions et l'isolation
    tenant.
8.  Aucun délai légal n'est inventé ou appliqué globalement sans
    validation.

## Première demande à Claude Code

Commence par l'étape 1 uniquement. Inspecte le code actuel sans modifier
de fichiers. Résume le modèle et le workflow existants, indique comment
le besoin s'intègre, puis propose le plus petit plan d'implémentation
possible. Ne code rien tant que l'audit et le plan n'ont pas été
présentés.
