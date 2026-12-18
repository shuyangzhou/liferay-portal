# Service Argument Scope

Flags a `long` parameter of a public remote service method that can take the primary key of a model from another company or another group without an annotation that says so. The argument validation advice checks a parameter only when it carries `@InCompany` or `@InGroup`, `@InCompany(omniadmin = true)` lets an omniadmin pass a model of another company, and `@AnyGroup` records that a parameter may take a model of another group. A parameter with `@CheckedByMethod` needs none of them, because the method body confines that argument to the scope of the call, and a method with `@CheckedByMethod` is skipped as a whole; neither may keep a scope annotation that the advice would still check. A remote service is a `*ServiceImpl` class that extends its generated `*ServiceBaseImpl`. In a local service (a `*LocalServiceImpl` that extends its `*LocalServiceBaseImpl`), it flags the scope annotations that do not belong to that layer.

A parameter resolves to a model by its name only:

- `companyId`, `countryId`, `groupId`, `organizationId`, `plid`, `regionId`, `roleId`, `userGroupId` and `userId` resolve to `Company`, `Country`, `Group`, `Organization`, `Layout`, `Region`, `Role`, `UserGroup` and `User`. Only `Layout` has a `groupId` column.
- Any other name resolves to the entity of the nearest `service.xml` whose only primary key column has that name and type `long`, and that has a local service and persistence. A name that matches more than one such entity does not resolve.

Seven shapes are reported, the first four in remote services and the last three in local services:

- `company`: the model has a `companyId` column, and the parameter has no `@InCompany`. A parameter with `@InGroup` is exempt when the method's `@GroupScope` parameter has `@InCompany`, or resolves to a model with a `companyId` column: the model must be in that group, so it is in that company too, and a `@GroupScope` argument of 0 or less makes the advice check the company of the model instead. The `lookup` attribute of `@InCompany` and `@InGroup` and the `omniadmin` attribute of `@InCompany` do not change these shapes.
- `group`: the method has a `long groupId` parameter without `@CheckedByMethod`, the model has a `groupId` column, and the parameter has neither `@AnyGroup` nor `@InGroup` with a `@GroupScope` parameter in the same method, and is not itself the `@GroupScope` parameter.
- `redundant`: the parameter has `@InCompany` and `@InGroup` while the first shape exempts it, so each call loads its model twice.
- `checked`: a parameter with `@CheckedByMethod` also has `@AnyGroup`, `@InCompany` or `@InGroup`, or a method with `@CheckedByMethod` has a parameter with `@AnyGroup`, `@GroupScope`, `@InCompany` or `@InGroup`. The two annotations contradict each other, and the advice still checks the parameter.
- `local-company`: a local service parameter has `@InCompany`. The current company is a concern of the remote caller; a local service serves any company.
- `local-added`: the branch adds or changes `@InCompany`, `@InGroup` or `@GroupScope` (or the model or lookup of one) on a local service parameter. `ServiceArgumentScopeCheck` never adds a scope annotation to a local service, and each one costs a model load on every call, so every such line needs a reason, judged below. This is the reverse of the remote direction: there the check flags missing annotations, here the validation questions present ones.
- `local-fetch`: a local service parameter has `@InGroup` whose lookup is `FETCH`, set by `lookup = ModelLookup.FETCH` or, without a `lookup`, by a method name that starts with `fetch`. For a `groupId` of 0 or less, a `FETCH` lookup accepts a model of any group in the current company, while a `GET` lookup accepts only a model whose `groupId` is that value.

## Source Formatter Candidate

This validation stands in for a Source Formatter check. Source Formatter catches the same code at format time and in CI without a pr-check run, so the check is the intended home of this rule, and this validation is the guard until it lands. When the check lands in `modules/util/source-formatter`, delete this file and its entry in `SKILL.md`.

- Check: `ServiceArgumentScopeCheck`
- Source Formatter pull request: TBD
- Ticket: TBD

## Match

`(ServiceImpl\.java|/service\.xml)$ &! ^(modules/third-party|workspaces)/`

A changed `service.xml` selects every service class next to it, because a new or changed entity can resolve the parameters of a class the branch does not touch.

## Command

This check is static and needs no build. It reads each service class that the branch keeps, top to bottom, and reports every parameter of the six shapes above, not only the lines the branch adds: the rule was applied to the whole repository, so any finding in a selected class is new.

The check uses `command grep` so each file is searched by the system grep rather than the shell's `grep` wrapper, which some environments route to another tool with its own defaults. Each finding prints as `<path>:<line>: <shape>: <parameter> of <method> (<model>)`.

```bash
SCAN='
	function get_attribute(name, tag,    value) {
		if (!match(tag, "(^|[[:space:]])" name "=\"[^\"]*\"")) {
			return ""
		}

		value = substr(tag, RSTART, RLENGTH)

		sub(/^[[:space:]]*[^=]*="/, "", value)
		sub(/"$/, "", value)

		return value
	}

	function get_line(position,    count, text) {
		text = substr(source, 1, position)

		count = gsub(/\n/, "", text)

		return count + 1
	}

	function has(annotation, index_) {
		return index(parameter_annotations[index_], " " annotation " ") > 0
	}

	function load_models(path,    company, entity, group, i, line, local_service, name, persistence, primary_columns_count, primary_name, primary_type, size, tag, tags, text) {
		model_name["companyId"] = "Company"
		model_name["countryId"] = "Country"
		model_name["groupId"] = "Group"
		model_name["organizationId"] = "Organization"
		model_name["plid"] = "Layout"
		model_name["regionId"] = "Region"
		model_name["roleId"] = "Role"
		model_name["userGroupId"] = "UserGroup"
		model_name["userId"] = "User"

		for (name in model_name) {
			core[name] = 1
			model_company[name] = 1
			model_group[name] = (name == "plid")
			models_count[name] = 1
		}

		if (path == "") {
			return
		}

		text = ""

		while ((getline line < path) > 0) {
			text = text " " line
		}

		close(path)

		size = split(text, tags, "<")

		for (i = 2; i <= size; i++) {
			tag = tags[i]

			if (tag ~ /^entity[[:space:]]/) {
				company = 0
				entity = get_attribute("name", tag)
				group = 0
				local_service = (get_attribute("local-service", tag) == "true")
				persistence = (get_attribute("persistence", tag) != "false")
				primary_columns_count = 0
			}
			else if (tag ~ /^column[[:space:]]/) {
				name = get_attribute("name", tag)

				if (name == "companyId") {
					company = 1
				}
				else if (name == "groupId") {
					group = 1
				}

				if (get_attribute("primary", tag) == "true") {
					primary_columns_count++
					primary_name = name
					primary_type = get_attribute("type", tag)
				}
			}
			else if (tag ~ /^\/entity/) {
				if (!local_service || !persistence || (primary_columns_count != 1) || (primary_type != "long") || (primary_name in core)) {
					continue
				}

				model_company[primary_name] = company
				model_group[primary_name] = group && (primary_name != "groupId")
				model_name[primary_name] = entity
				models_count[primary_name]++
			}
		}
	}

	function parse_parameter(offset, text,    annotation, arguments, character, depth, i, j, open, rest, size, words) {
		parameters_count++

		i = 1

		while ((i <= length(text)) && (substr(text, i, 1) ~ /[[:space:]]/)) {
			i++
		}

		parameter_annotations[parameters_count] = " "
		parameter_line[parameters_count] = get_line(offset + i - 1)
		parameter_lookup[parameters_count] = ""

		while (substr(text, i, 1) == "@") {
			j = i + 1

			while ((j <= length(text)) && (substr(text, j, 1) ~ /[[:alnum:]_.]/)) {
				j++
			}

			annotation = substr(text, i + 1, j - i - 1)

			sub(/^.*\./, "", annotation)

			parameter_annotations[parameters_count] = parameter_annotations[parameters_count] annotation " "

			if (substr(text, j, 1) == "(") {
				depth = 0
				open = j

				while (j <= length(text)) {
					character = substr(text, j, 1)

					j++

					if (character == "(") {
						depth++
					}
					else if (character == ")") {
						depth--

						if (depth == 0) {
							break
						}
					}
				}

				arguments = substr(text, open, j - open)

				if ((annotation == "InGroup") && (arguments ~ /ModelLookup\.FETCH/)) {
					parameter_lookup[parameters_count] = "FETCH"
				}
				else if ((annotation == "InGroup") && (arguments ~ /ModelLookup\.GET/)) {
					parameter_lookup[parameters_count] = "GET"
				}
			}

			i = j

			while ((i <= length(text)) && (substr(text, i, 1) ~ /[[:space:]]/)) {
				i++
			}
		}

		rest = substr(text, i)

		sub(/^final[[:space:]]+/, "", rest)

		size = split(rest, words, /[[:space:]]+/)

		if ((size > 0) && (words[size] == "")) {
			size--
		}

		parameter_name[parameters_count] = (size >= 2) ? words[size] : ""
		parameter_type[parameters_count] = (size == 2) ? words[1] : ""
	}

	function report(index_, method_name, shape) {
		print parameter_line[index_] "\t" shape "\t" parameter_name[index_] "\t" method_name "\t" model_name[parameter_name[index_]]
	}

	function is_resolved(index_,    name) {
		name = parameter_name[index_]

		return (parameter_type[index_] == "long") && (name in models_count) && (models_count[name] == 1)
	}

	function scan_method(method_name, checked_by_method,    group_id, group_scope, group_scope_in_company, i) {
		if (local_service) {
			for (i = 1; i <= parameters_count; i++) {
				if (has("InCompany", i)) {
					report(i, method_name, "local-company")
				}

				if (has("InGroup", i) && ((parameter_lookup[i] == "FETCH") || ((parameter_lookup[i] == "") && (method_name ~ /^fetch/)))) {
					report(i, method_name, "local-fetch")
				}
			}

			return
		}

		for (i = 1; i <= parameters_count; i++) {
			if ((checked_by_method && (has("AnyGroup", i) || has("GroupScope", i) || has("InCompany", i) || has("InGroup", i))) || (has("CheckedByMethod", i) && (has("AnyGroup", i) || has("InCompany", i) || has("InGroup", i)))) {
				report(i, method_name, "checked")
			}
		}

		if (checked_by_method) {
			return
		}

		group_id = 0
		group_scope = 0

		for (i = 1; i <= parameters_count; i++) {
			if (has("GroupScope", i)) {
				group_scope = i
			}

			if ((parameter_type[i] == "long") && (parameter_name[i] == "groupId") && !has("CheckedByMethod", i)) {
				group_id = 1
			}
		}

		group_scope_in_company = 0

		if (group_scope) {
			if (has("InCompany", group_scope) || (is_resolved(group_scope) && model_company[parameter_name[group_scope]])) {
				group_scope_in_company = 1
			}
		}

		for (i = 1; i <= parameters_count; i++) {
			if (!is_resolved(i) || has("CheckedByMethod", i)) {
				continue
			}

			if (group_id && model_group[parameter_name[i]] && !has("AnyGroup", i) && !has("GroupScope", i) && !(group_scope && has("InGroup", i))) {
				report(i, method_name, "group")
			}

			if (!model_company[parameter_name[i]]) {
				continue
			}

			if (group_scope && has("InGroup", i) && group_scope_in_company) {
				if (has("InCompany", i)) {
					report(i, method_name, "redundant")
				}

				continue
			}

			if (!has("InCompany", i)) {
				report(i, method_name, "company")
			}
		}
	}

	{
		source = source $0 "\n"
	}

	END {
		if (!match(source, /[[:space:]]extends[[:space:]]+[[:alnum:]_.]*ServiceBaseImpl[[:space:]{]/)) {
			exit
		}

		local_service = (substr(source, RSTART, RLENGTH) ~ /LocalServiceBaseImpl/)

		load_models(service_xml)

		position = 1

		while (match(substr(source, position), /\n\tpublic [^;{=(]*\(/)) {
			checked_by_method = 0
			header = substr(source, position + RSTART, RLENGTH - 1)
			header_lines_count = split(substr(source, position, RSTART), header_lines, "\n")

			for (k = header_lines_count - 1; (k >= 1) && (header_lines[k] != ""); k--) {
				if (header_lines[k] ~ /^\t@CheckedByMethod[[:space:]]*$/) {
					checked_by_method = 1
				}
			}

			start = position + RSTART + RLENGTH - 1
			position = start

			if ((header ~ /[[:space:]](static|class|interface|enum|record)[[:space:]]/) || (header ~ /[[:space:]](class|interface|enum|record)$/)) {
				continue
			}

			method_name = header

			sub(/[[:space:]]*\($/, "", method_name)
			sub(/^.*[[:space:]]/, "", method_name)

			depth = 0
			parameter_start = start
			parameters_count = 0
			quoted = 0

			for (i = start; i <= length(source); i++) {
				character = substr(source, i, 1)

				if (character == "\"") {
					quoted = !quoted
				}

				if (quoted) {
					continue
				}

				if ((character == "(") || (character == "<")) {
					depth++
				}
				else if ((character == ")") || (character == ">")) {
					if (depth == 0) {
						if (i > parameter_start) {
							parse_parameter(parameter_start - 1, substr(source, parameter_start, i - parameter_start))
						}

						break
					}

					depth--
				}
				else if ((character == ",") && (depth == 0)) {
					parse_parameter(parameter_start - 1, substr(source, parameter_start, i - parameter_start))

					parameter_start = i + 1
				}
			}

			position = i

			scan_method(method_name, checked_by_method)
		}
	}
'

function _get_service_xml {
	local dir

	dir=$(dirname "${1}")

	while [[ ${dir} != . ]]
	do
		if [[ -f ${dir}/service.xml ]]
		then
			echo "${dir}/service.xml"

			return
		fi

		if [[ -f ${dir}/bnd.bnd ]]
		then
			return
		fi

		dir=$(dirname "${dir}")
	done
}

FINDINGS=$(
	bash "${SKILL_DIR}/select_paths.sh" "${MERGE_BASE}" "${VALIDATION_FILE}" | while IFS= read -r FILE
	do
		if [[ ${FILE} == */service.xml ]]
		then
			[[ -f ${FILE} ]] || continue

			git ls-files -- "$(dirname "${FILE}")/*ServiceImpl.java"
		else
			echo "${FILE}"
		fi
	done | sort --unique | while IFS= read -r FILE
	do
		[[ -f ${FILE} ]] || continue

		command grep --extended-regexp --quiet --regexp='ServiceBaseImpl' "${FILE}" || continue

		awk -v service_xml="$(_get_service_xml "${FILE}")" "${SCAN}" "${FILE}" | while IFS=$'\t' read -r LINE SHAPE PARAMETER METHOD MODEL
		do
			echo "${FILE}:${LINE}: ${SHAPE}: ${PARAMETER} of ${METHOD} (${MODEL})"
		done

		[[ ${FILE} == *LocalServiceImpl.java ]] || continue

		git diff --unified=0 "${MERGE_BASE}" -- "${FILE}" | awk -v file="${FILE}" '
			/^@@/ {
				line = $3

				sub(/^\+/, "", line)
				sub(/,.*/, "", line)

				line = line - 1

				next
			}

			/^\+\+\+/ {
				next
			}

			/^\+/ {
				line++

				if ($0 ~ /@(InCompany|InGroup|GroupScope)/) {
					text = substr($0, 2)

					gsub(/^[[:space:]]+/, "", text)

					print file ":" line ": local-added: " text
				}
			}
		'
	done
)

printf '%s' "${FINDINGS}"
```

**Judge this from `${FINDINGS}` and never from the exit status**, which carries no verdict in either direction. The loop's status is whatever its last iteration happened to leave behind, so it reports on the diff's last file rather than on the diff.

Run the loop from `${REPO_ROOT}`. The changed paths are relative to the repository root, so from any directory below it, every file test fails and the check passes without scanning anything.

Use `while read` rather than a `for` over an unquoted substitution, so a path holding whitespace stays one file rather than splitting into several.

When `${FINDINGS}` is empty, every resolved parameter of the selected classes carries its annotation, so the validation passes.

A `local-added` finding is NEEDS-JUDGMENT, never a silent pass. Find the commit that adds the line (`git log --format=%H%n%B -S'<annotation text>' "${MERGE_BASE}"..HEAD -- <file>`) and read its message. The line passes only when that message states one of these reasons:

- It converts a hand-written scope check that the same commit removes from the method, naming where the check came from.
- The local method receives unvalidated IDs from a request path that no remote service checks first, naming that caller.

It fails when the remote service that delegates to the method already checks the same argument (a second load of the same model on every call), when the message only cites consistency, or when it states no reason. The `local-company` and `local-fetch` shapes still apply to a line that passes.

Otherwise, every line is a finding, except a `local-added` line whose commit states a valid reason. The validation fails. Report the message below to the developer with one row for each finding, giving the path and the line as the finding prints them, and return it as the failure note. A `company`, `redundant`, `local-company` or `local-fetch` finding has one fix; a `group` or `checked` finding needs a decision by the developer, so do not suggest one of its two fixes over the other.

```markdown
**A service parameter has a missing or misplaced scope annotation.** The argument validation advice checks only annotated parameters, and some checks belong to one layer only.

- `company`: decide the parameter explicitly. `ServiceArgumentScopeCheck` has three outcomes: it adds `@InCompany` when the method loads or writes the model with the parameter, adds `@CheckedByMethod` when the method never reads it or, in a read method, only passes it to finder queries that also bind the checked `groupId` or `companyId` of the call, and reports every other parameter, because it cannot decide it. Add `@InCompany(model = <model>.class)` (`@InCompany` for `companyId`) when the method loads or writes the model with it, `@InCompany(omniadmin = true)` when an omniadmin may act on another company by design, or `@CheckedByMethod` when you can show that the method confines it to the scope of the call.
- `group`: add `@InGroup(model = <model>.class)` and `@GroupScope` on the method's `groupId` parameter when the model must be in that group, or `@AnyGroup` when it may come from another group (for example, a copy or move across groups).
- `redundant`: remove `@InCompany`; `@InGroup` already keeps the model in the company of the `@GroupScope` parameter.
- `checked`: remove the scope annotation when the method body confines the argument, or remove `@CheckedByMethod` when the advice should check it.
- `local-company`: remove `@InCompany` from the local service; check the company in the remote service that calls it.
- `local-fetch`: set `lookup = ModelLookup.GET` on `@InGroup`.
- `local-added`: state in the commit message why the local method needs this check (the hand-written check it replaces, or the request path that reaches it unchecked), or remove it when the remote service already checks the argument.

| File | Line | Shape | Parameter | Method | Model |
| --- | --- | --- | --- | --- | --- |
| <file> | <line> | <shape> | <parameter> | <method> | <model> |
```

## Time Estimate

~10-60 sec (static, no build).