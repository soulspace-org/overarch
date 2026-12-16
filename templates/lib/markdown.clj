(ns lib.markdown
  "Functions for templates generating Markdown files."
  (:require [clojure.string :as str]
            [lib.text :as t]
            [org.soulspace.overarch.adapter.template.model-api :as m]
            [org.soulspace.overarch.adapter.template.view-api :as v]))

;;;
;;; Markdown Links
;;;

;; TODO extract path building (path, relative-path) 

(defn link-path
  "Returns the path to the element `e`, using the optional `context` for customization.
   The path contains the basename of the file without the extension."
  [e context]
  (str
   (when (seq (:subdir context))
     (str (:subdir context) "/"))
   (when (seq (:namespace-prefix context))
     (str (:namespace-prefix context) "/"))
   (when (seq (m/element-namespace-path e))
     (str (m/element-namespace-path e) "/"))
   (when (seq (:namespace-suffix context))
     (str (:namespace-suffix context) "/"))
   (when (seq (:prefix context))
     (:prefix context))
   (name (:id e))
   (when (seq (:suffix context))
     (:suffix context)))
  )

(defn relative-link-path
  "Returns the relative path from the current element `c` to the element `e`, using the optional `context` for customization.
   The path contains the basename of the file without the extension."
  [c e context]
  (str
   (when (seq (m/root-path c))
     (str (m/root-path c) "/"))
   (when (seq (:namespace-prefix context))
     (str (:namespace-prefix context) "/"))
   (when (seq (m/element-namespace-path e))
     (str (m/element-namespace-path e) "/"))
   (when (seq (:namespace-suffix context))
     (str (:namespace-suffix context) "/"))
   (when (seq (:prefix context))
     (:prefix context))
   (name (:id e))
   (when (seq (:suffix context))
     (:suffix context))))

(defn element-link
  "Renders a link to the element `e`, using the optional `context` for customization."
  ([e]
   (element-link e {}))
  ([e context]
   (str "[" (:name e) "]"
        "("
        (link-path e context)
        (if (seq (:extension context))
          (str "." (:extension context))
          ".md")
        ")")))

(defn relative-element-link
  "Renders a relative link from the current element `c` to the element `e`, using the optional `context` for customization."
  ([c e]
   (relative-element-link c e {}))
  ([c e context]
   (str "[" (:name e) "]"
        "("
        (relative-link-path c e context)
        (if (seq (:extension context))
          (str "." (:extension context))
          ".md")
        ")")))

(defn view-link
  "Renders an image link to the view `v`, using the optional `context` for customization."
  ([v]
   (view-link v {}))
  ([v context]
   (str "[" (v/title v) "]"
        "("
        (link-path v context)
        (if (seq (:extension context))
          (str "." (:extension context))
          ".md")
        ")")))

(defn relative-view-link
  "Renders a relative image link from the current element `c` to the view `v`, using the optional `context` for customization."
  ([c v]
   (relative-view-link c v {}))
  ([c v context]
   (str "[" (v/title v) "]"
        "("
        (relative-link-path c v context)
        (if (seq (:extension context))
          (str "." (:extension context))
          ".md")
        ")")))

(defn diagram-link
  "Renders an image link to the view `v`, using the optional `context` for customization."
  ([v]
   (diagram-link v {}))
  ([v context]
   (str "![" (v/title v) "]"
        "("
        (link-path v context)
        (if (seq (:extension context))
          (str "." (:extension context))
          ".png")
        ")")))

(defn relative-diagram-link
  "Renders a relative image link from the current element `c` to the view `v`, using the optional `context` for customization."
  ([c v]
   (relative-diagram-link c v {}))
  ([c v context]
   (str "![" (v/title v) "]"
        "("
        (relative-link-path c v context)
        (if (seq (:extension context))
          (str "." (:extension context))
          ".png")
        ")")))

(defn file-link
  "Renders a link to the file `f`, using the optional `context` for customization."
  ([filename name]
   (str "[" name "]"
        "(" filename ")")))

(defn relative-file-link
  "Renders a relative link from the current element `c` to the file `f`, using the optional `context` for customization."
  ([c filename name]
   (str "[" name "]"
        "("
        (when (seq (m/root-path c))
          (str (m/root-path c) "/"))
        filename
        ")")))

(defn image-link
  "Renders an image link to the file `f`, using the optional `context` for customization."
  ([filename name]
   (str "![" name "]"
        "(" filename ")")))

(defn relative-image-link
  "Renders a relative image link from the current element `c` to the file `f`, using the optional `context` for customization."
  ([c filename name]
   (str "![" name "]"
        "("
        (when (seq (m/root-path c))
          (str (m/root-path c) "/"))
        filename
        ")")))

;;;
;;; Markdown Tables
;;;

;; TODO generic table with vector of keys
;; TODO criteria as parameter to filter elements

(defn node-description-table-row
  "Generates the markdown for a description table row for `node` and `parent`."
  [parent node]
  (str "| " (relative-element-link parent node) " | " (t/single-line (:desc node)) " |")
  )

(defn node-description-table
  "Generates the markdown for a description table for nodes of the `type` in `coll` in the context of the `node`."
  [parent type coll]
  (str "| " (t/type-name type) " | Description |\n"
       "|---|---|"
       (apply str
              (for [node (sort-by :name coll)]
                (str "\n" (node-description-table-row parent node))))))

(defn node-type-description-table-row
  "Generates the markdown for a description table row with type for `node` and `parent`."
  [parent node]
  (str "| " (relative-element-link parent node) " | " (t/type-name (:el node)) " | " (t/single-line (:desc node)) " |"))

(defn node-type-description-table
  "Generates the markdown for a description table with the element type of the nodes in `coll` in the context of the `parent`."
  [parent coll]
  (str "| Node | Type | Description |\n"
       "|---|---|---|"
       (apply str
              (for [node (sort-by (juxt :name :id) coll)]
                (str "\n" (node-type-description-table-row parent node))))))

(defn node-type-subtype-description-table-row
  "Generates the markdown for a description table row with type and subtype for `node` and `parent`."
  [parent node]
  (str "| " (relative-element-link parent node) " | " (get t/type->name (:type node) (str/capitalize (name (:type node)))) " | " (t/single-line (:desc node)) " |"))

(defn node-type-subtype-description-table
  "Generates the markdown for a description table with type and subtype for nodes of the `type` in `coll` in the context of the `node`."
  [parent coll]
  (str "| Node | Type | Description |\n"
       "|---|---|---|"
       (apply str
              (for [node (sort-by :name coll)]
                (str "\n" (node-type-description-table-row parent node))))))

(defn relation-sort-key
  "Returns the sort key for the relation `rel`, ordering by index and name."
  [rel]
  [(or (:index rel) 0) (or (:name rel) "") (str (:id rel))])

(defn relation-description-table-row
  "Generates the markdown for a description table row for the `relation` in the `model`."
  [model node rel]
  (str "| " (relative-element-link node (m/referrer model rel)) " | " (:name rel) " | " (relative-element-link node (m/referred model rel)) " | " (t/single-line (:desc rel)) " |"))

(defn relation-description-table
  "Generates the markdown for a description table for relations in `coll` in the context of the `node` and the `model`."
  [model node coll]
  (str "| From | Name | To | Description |\n"
       "|---|---|---|---|"
       (apply str
              (for [rel (sort-by relation-sort-key coll)]
                (str "\n" (relation-description-table-row model node rel))))))

(defn technical-relation-description-table-row
  "Generates the markdown for a description table row for the technical `relation` in the `model`."
  [model node rel]
  (str "| " (relative-element-link node (m/referrer model rel)) " | " (:name rel) " | " (relative-element-link node (m/referred model rel)) " | " (str/join ", " (:tech rel)) " | " (t/single-line (:desc rel)) " |"))

(defn technical-relation-description-table
  "Generates the markdown for a description table for technical relations in `coll` in the context of the `node` and the `model`."
  [model node coll]
  (str "| From | Name | To | Technology | Description |\n"
       "|---|---|---|---|---|"
       (apply str
              (for [rel (sort-by relation-sort-key coll)]
                (str "\n" (technical-relation-description-table-row model node rel))))))

(defn relation-type-description-table-row
  "Generates the markdown for a description table row with the relation type for the `relation` in the `model`."
  [model node rel]
  (str "| " (relative-element-link node (m/referrer model rel)) " | " (some-> (:el rel) name) " | " (:name rel) " | " (relative-element-link node (m/referred model rel)) " | " (t/single-line (:desc rel)) " |"))

(defn relation-type-description-table
  "Generates the markdown for a description table with the relation type for relations in `coll` in the context of the `node` and the `model`."
  [model node coll]
  (str "| From | Type | Name | To | Description |\n"
       "|---|---|---|---|---|"
       (apply str
              (for [rel (sort-by (juxt :el relation-sort-key) coll)]
                (str "\n" (relation-type-description-table-row model node rel))))))

;;;
;;; Relation sections for node documentation
;;;

(def node-relation-sections
  "Specification of the relation sections of a node documentation.
   For every relation type `:el` the section `:out` lists the relations of the node (the node is the referrer),
   the section `:in` lists the relations pointing to the node (the node is the referred).
   The `:kind` selects the rendering: `:nodes` lists the nodes at the other end of the relation
   with their type, `:relations` lists the relations, `:technical` lists the relations with their technology."
  [; generic relations
   {:el :implements :kind :nodes :out "Implements" :in "Implemented by"}
   {:el :role-in :kind :nodes :out "Role in" :in "Roles"}
   {:el :responsible-for :kind :nodes :out "Responsible for" :in "Responsible Parties"}
   {:el :required-for :kind :nodes :out "Required for" :in "Requires"}
   {:el :permission-of :kind :nodes :out "Permission of" :in "Permissions"}
   {:el :granted-for :kind :nodes :out "Granted for" :in "Granted Permissions"}
   {:el :collaborates-with :kind :nodes :out "Collaborates with" :in "Collaboration Partners"}
   ; concept model
   {:el :is-a :kind :nodes :out "Superordinates" :in "Subordinates"}
   {:el :has :kind :nodes :out "Features" :in "Feature of"}
   {:el :part-of :kind :nodes :out "Part of" :in "Parts"}
   ; domain model
   {:el :triggers :kind :nodes :out "Triggers" :in "Triggered by"}
   ; use case model
   {:el :uses :kind :nodes :out "Uses" :in "Used by"}
   {:el :include :kind :nodes :out "Included Use Cases" :in "Including Use Cases"}
   {:el :extends :kind :nodes :out "Extended Use Cases" :in "Extending Use Cases"}
   {:el :generalizes :kind :nodes :out "Generalizes" :in "Generalized by"}
   ; process model
   {:el :input-of :kind :nodes :out "Input of" :in "Inputs"}
   {:el :output-of :kind :nodes :out "Output of" :in "Outputs"}
   {:el :artifact-of :kind :nodes :out "Artifact of" :in "Artifacts"}
   {:el :version-of :kind :nodes :out "Version of" :in "Versions"}
   {:el :constraint-for :kind :nodes :out "Constraint for" :in "Constraints"}
   {:el :control-for :kind :nodes :out "Control for" :in "Controls"}
   {:el :decision-for :kind :nodes :out "Decision for" :in "Decisions"}
   {:el :goal-for :kind :nodes :out "Goal for" :in "Goals"}
   {:el :non-goal-for :kind :nodes :out "Non-Goal for" :in "Non-Goals"}
   {:el :regulation-for :kind :nodes :out "Regulation for" :in "Regulations"}
   {:el :risk-for :kind :nodes :out "Risk for" :in "Risks"}
   {:el :test-for :kind :nodes :out "Test for" :in "Tests"}
   {:el :stakeholder-of :kind :nodes :out "Stakeholder of" :in "Stakeholders"}
   ; architecture model
   {:el :request :kind :technical :out "Outgoing Synchronous Requests" :in "Incoming Synchronous Requests"}
   {:el :response :kind :technical :out "Outgoing Responses" :in "Incoming Responses"}
   {:el :publish :kind :technical :out "Outgoing Asynchronous Publish/Produce" :in "Incoming Asynchronous Publish/Produce"}
   {:el :subscribe :kind :technical :out "Outgoing Asynchronous Subscribe/Consume" :in "Incoming Asynchronous Subscribe/Consume"}
   {:el :send :kind :technical :out "Outgoing Asynchronous Sends" :in "Incoming Asynchronous Sends"}
   {:el :dataflow :kind :technical :out "Outgoing Dataflows" :in "Incoming Dataflows"}
   {:el :step :kind :relations :out "Outgoing Steps" :in "Incoming Steps"}
   {:el :instance-of :kind :nodes :out "Instance of" :in "Instances"}
   ; deployment model
   {:el :deployed-to :kind :nodes :out "Deployed to" :in "Deployed Elements"}
   {:el :link :kind :technical :out "Links to" :in "Linked from"}
   ; state machine model
   {:el :transition :kind :relations :out "Outgoing Transitions" :in "Incoming Transitions"}
   ; code model
   {:el :implementation :kind :nodes :out "Implemented Interfaces" :in "Implementing Classes"}
   {:el :inheritance :kind :nodes :out "Inherits from" :in "Inherited by"}
   {:el :aggregation :kind :relations :out "Outgoing Aggregations" :in "Incoming Aggregations"}
   {:el :association :kind :relations :out "Outgoing Associations" :in "Incoming Associations"}
   {:el :composition :kind :relations :out "Outgoing Compositions" :in "Incoming Compositions"}
   {:el :dependency :kind :relations :out "Outgoing Dependencies" :in "Incoming Dependencies"}])

(def covered-relation-types
  "The relation types, which are rendered in specific sections of the node documentation."
  (into #{:contained-in} (map :el) node-relation-sections))

(defn- section-markdown
  "Returns the markdown for a section with the `heading` and the `table`."
  [heading table]
  (str "\n## " heading "\n" table "\n"))

(defn- relation-section-markdown
  "Returns the markdown for the section of the given `direction` (:out or :in) of the relation `section` of the `node`."
  [model node {:keys [el kind] :as section} direction]
  (let [out? (= direction :out)
        criteria {:el el}
        heading (get section direction)]
    (when-let [coll (seq (case kind
                           :nodes (if out?
                                    (m/referred-nodes model node criteria)
                                    (m/referring-nodes model node criteria))
                           (if out?
                             (m/referred-relations model node criteria)
                             (m/referring-relations model node criteria))))]
      (section-markdown heading
                        (case kind
                          :nodes (node-type-description-table node coll)
                          :relations (relation-description-table model node coll)
                          :technical (technical-relation-description-table model node coll))))))

(defn relation-sections-markdown
  "Returns the markdown for the relation sections of the `node` in the `model`.
   Relations without a specific section are listed in a section for other relations."
  [model node]
  (let [other-relations (->> (concat (m/referred-relations model node)
                                     (m/referring-relations model node))
                             (remove #(contains? covered-relation-types (:el %)))
                             (distinct)
                             (seq))]
    (str (apply str
                (for [section node-relation-sections
                      direction [:out :in]]
                  (relation-section-markdown model node section direction)))
         (when other-relations
           (section-markdown "Other Relations"
                             (relation-type-description-table model node other-relations))))))

