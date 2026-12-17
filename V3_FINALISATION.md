# POTTAL AI V3 — Finalisation backend

## 1. Intégration dans le projet Windows

1. Sauvegarder la branche V3 locale et son fichier `.env` (ne pas partager ce dernier).
2. Extraire cette archive dans un dossier temporaire.
3. Copier son contenu dans `E:\GestionAssociations`, en acceptant de remplacer les fichiers existants. L'archive ne contient pas de `.env`, `.git`, `target` ni de données utilisateur.
4. Depuis PowerShell :

```powershell
cd E:\GestionAssociations
mvn clean verify
```

Si Maven n'est pas installé globalement : `.\mvnw.cmd clean verify`.
Ne pas masquer les échecs de tests avec `-DskipTests`. Le test de contexte externe
est facultatif et utilise `RUN_EXTERNAL_CONTEXT_TEST=true` lorsque les services de test
et la configuration sont disponibles.

**État de validation :** le wrapper Maven n'a pas pu télécharger sa distribution dans
l'environnement de préparation. Les tests JUnit/Mockito ont été ajoutés mais restent
à exécuter avec Maven sur le poste local avant déploiement.

## 2. Base de données

La fonctionnalité de consolidation ne crée aucune nouvelle table financière et n'écrit
aucune donnée. Elle utilise `associations.parent_association_id` et
`associations.reference_currency` déjà introduites dans la V3.

Sur une base V3 déjà migrée, aucune nouvelle migration structurelle n'est nécessaire.
Le fichier `database/V3_hierarchy_consolidation.sql` fournit une vérification/migration
idempotente de ces colonnes, de la clé étrangère et de l'index. Exécuter uniquement sur
la branche de test identifiée, après sauvegarde. Ce script n'initialise pas une base
V2 complète et ne crée pas les tables financières existantes de V3.

Les associations historiques sans devise restent à compléter individuellement avec leur
devise réelle, jamais avec une devise arbitraire. Les nouvelles associations exigent une
devise via le service backend. Garder `DB_DDL_AUTO=validate` en environnement déployé.

## 3. API

| Méthode | Route | Portée |
| --- | --- | --- |
| GET | `/v1/associations/{associationId}/finances/summary` | Association seule (inchangé) |
| GET | `/v1/associations/{associationId}/finances/summary/consolidated` | Association sélectionnée et descendants autorisés |
| GET | `/v1/associations/{associationId}/finances/reports/pdf` | Export individuel existant |
| GET | `/v1/associations/{associationId}/finances/reports/excel` | Export individuel existant |

Le nouvel endpoint est documenté dans Swagger avec les réponses 200, 400, 401, 403, 404 et 500.

La réponse JSON consolidée contient :

- `associationId`, `associationName`, `referenceCurrency`, `calculatedAt` : contexte de consolidation ;
- `scopeComplete` : indique si l'intégralité de la hiérarchie sélectionnée a été parcourue avec les droits nécessaires ;
- `consolidationComplete` : indique si toutes les sections du périmètre et leurs données sont complètes ;
- `totals` : paiements bruts, frais, nets, restes à payer, budgets et dépenses, compteurs ;
- `sections[]` : association sélectionnée puis ses descendants autorisés (une fois chacun), avec `localSummary`, `reportingRate`, `convertedTotals` et `consolidationComplete` ;
- `warnings[]` : anomalies ou données indisponibles.

Les champs de `totals` et `convertedTotals` sont :

```text
totalGrossPayments, totalTransferFees, totalNetPayments,
totalOutstandingContributions, totalProjectBudget, totalProjectExpenses,
remainingProjectBudget, budgetConsumptionPercentage,
totalContributions, paidContributions, pendingContributions,
overdueContributions, cancelledContributions, totalPayments,
partiallyPaidContributions, legacyPaidContributions, totalProjects
```

Chaque montant est un nombre JSON ou `null`. Les compteurs sont des entiers ou
`null` lorsqu'une section autorisée ne peut pas produire de synthèse.

## 4. Sécurité et règles de calcul

- SUPER_ADMIN : accès aux associations de la hiérarchie sélectionnée.
- ADMIN : rôle administrateur local et permission `ASSOCIATION_FINANCIAL_READ` pour
  la racine **et chaque section**. Être administrateur d'une mère ne donne aucun droit
  implicite sur ses antennes. Une section exclue n'est pas chargée financièrement et
  ses identifiants, noms, montants ou nombre ne sont pas retournés.
- USER : pas d'accès à la synthèse consolidée.
- Une association indépendante produit une synthèse d'une seule section.
- Une association fille consultée directement ne remonte pas aux mères/sœurs.
- Les descendants autorisés restent inclus même si une section intermédiaire n'est pas
  autorisée. Un périmètre restreint porte un avertissement et ne doit pas être présenté
  comme le total global de l'organisation.
- La synthèse repose sur les montants locaux existants. Les montants comptabilisés
  restent historiques dans la devise de l'association qui les a enregistrés. Pour la
  présentation consolidée, ces totaux locaux sont convertis vers la devise de la
  racine au taux de reporting disponible à la date du calcul. Les budgets et restes
  à payer suivent les conversions indicatives du module individuel.
- Un taux manquant pour un montant connu non nul rend ce total indisponible
  (`null`), jamais zéro. Les montants originaux restent consultables dans la synthèse
  locale. Un total local indisponible reste indisponible après consolidation, même
  si un taux direct depuis une devise originale existe.
- Arrondi dans la devise de référence après addition des montants locaux convertis.
  De petits écarts entre l'addition de lignes déjà arrondies à l'écran et un total
  arrondi globalement sont possibles. Les taux réellement disponibles peuvent être
  enregistrés par le SUPER_ADMIN via le module de taux existant.
- Le résultat est une synthèse cumulative de gestion ; ce n'est pas un solde bancaire,
  un bilan comptable, ou une consolidation comptable avec élimination des transferts
  inter-associations (non modélisés dans cette version).

## 5. POTTAL AI

L'outil `get_consolidated_financial_summary` est enregistré en lecture seule et
utilise exclusivement l'association de la conversation. Le service applique les
mêmes autorisations que l'API, sans identifiant fourni par le modèle. Aucun nouveau
droit d'écriture ou de confirmation d'action n'est nécessaire.

Exemple : « Donne-moi la synthèse financière consolidée de cette association et de
ses antennes. Distingue les montants locaux, les conversions et les données manquantes. »

## 6. Validation et mise en production

Après `mvn clean verify`, démarrer le backend avec la configuration de la base
de test, puis ouvrir Swagger : `http://localhost:8082/swagger-ui.html`.

| Vérification | Résultat attendu |
| --- | --- |
| Association indépendante | 200 ; une section |
| Mère EUR avec antennes XOF et USD | 200 ; sections autorisées, montants convertis |
| Antenne imbriquée | Une seule inclusion par association |
| Taux USD/EUR absent | Montants concernés null et avertissement |
| Admin sans droits sur une antenne | Aucun détail de cette antenne ; périmètre restreint |
| Admin sans droit financier sur la racine | 403 |
| Utilisateur normal | 403 |
| Token absent | 401 |
| Identifiant inexistant (SUPER_ADMIN) | 404 |
| PDF et Excel individuels | 200 ; fichiers non vides |
| Chat IA en contexte mère | Outil consolidé, lecture seule et avertissements |
| Chat IA en contexte fille | Résultats limités à sa propre hiérarchie |

Les tests unitaires couvrent l'indépendance, l'inclusion récursive, la conversion,
les taux manquants, les restrictions de droits, une anomalie de cycle et les devises
historiques non définies.

Avant mise en production : sauvegarder la base, faire tourner les tests et valider
l'API avec de vrais comptes distincts, vérifier le frontend, puis déployer le backend
sur Render et le frontend sur Vercel. Conserver les secrets dans les variables
d'environnement de chaque service, et renouveler les identifiants déjà partagés.
Ne pas valider le déploiement tant que les tests fonctionnels restent non exécutés.

**Limites de la livraison backend :** les exports PDF/Excel continuent à représenter
l'association seule. Le nouvel endpoint fournit les données consolidées en JSON.
Les exports consolidés et l'adaptation visuelle nécessitent une intégration dédiée
ou une extension des exports existants. Les tâches planifiées, Flyway et la trésorerie
complète ne sont pas ajoutés dans cette étape.
