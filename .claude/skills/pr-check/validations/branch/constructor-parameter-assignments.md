# Constructor Parameter Assignments

Flags an assignment of a constructor parameter to its field, such as `_name = name;`, that comes after an assignment of another value to a field at the start of the constructor. The parameter assignments come first, in the order of the signature, then one blank line, then the other assignments. Source Formatter sorts these assignments only when they sit on adjacent lines, so a blank line between them hides the order from it.

## Source Formatter Candidate

This validation stands in for a Source Formatter check. Source Formatter catches the same code at format time and in CI without a pr-check run, so the check is the intended home of this rule, and this validation is the guard until it lands. When the check lands in `modules/util/source-formatter`, delete this file and its entry in `SKILL.md`.

- Check: `JavaConstructorParametersCheck`
- Source Formatter pull request: TBD
- Ticket: TBD

## Match

`\.java$ &! ^(modules/third-party|workspaces)/`

## Command

This check is static and needs no build. It walks each changed Java file that the branch keeps and reads every constructor with parameters the way Source Formatter does: the field assignments that start its body, after an optional `super(...)` or `this(...)` call and across blank lines, up to the first other statement. An assignment is a parameter assignment when its field has the name of a parameter and its value uses that parameter. It reports a parameter assignment that comes after any other assignment, unless moving it up could change what the constructor does: when it does more than assign the parameter, when the parameter is reassigned before it, or when an assignment it would move above uses `this` or `super`, reads its field, creates an instance of a nested class that is not static, or calls a method that the file does not declare static. It reports the first line of each such assignment, and only when the branch adds a line between the first other assignment and the end of that assignment, so a branch that leaves an existing constructor alone does not fail on it.

Each finding prints as `<path>:<line>: parameter-assignment`.

```bash
SCAN='
	function blank_literals(s,    c, n, out, p, q) {
		n = length(s)
		out = ""
		p = 1

		while (p <= n) {
			c = substr(s, p, 1)

			if ((c != "\"") && (c != squote)) {
				out = out c
				p++

				continue
			}

			out = out c
			q = p + 1

			while ((q <= n) && (substr(s, q, 1) != c) && (substr(s, q, 1) != "\n")) {
				if (substr(s, q, 1) == "\\") {
					out = out " "
					q++
				}

				out = out " "
				q++
			}

			if (q <= n) {
				out = out substr(s, q, 1)
			}

			p = q + 1
		}

		return out
	}

	function find_token(s, token, left, right,    after, before, offset, position) {
		offset = 0

		while ((position = index(substr(s, offset + 1), token)) > 0) {
			offset += position

			before = (offset > 1) ? substr(s, offset - 1, 1) : ""
			after = substr(s, offset + length(token), 1)

			if (((before == "") || (before !~ left)) && ((after == "") || (after !~ right))) {
				return offset
			}
		}

		return 0
	}

	function has_instance_access(value,    before, call, offset, position, preceding, rest, t) {
		t = blank_literals(value)

		if (find_token(t, "this", "[[:alnum:]_$]", "[[:alnum:]_$]") || find_token(t, "super", "[[:alnum:]_$]", "[[:alnum:]_$]")) {
			return 1
		}

		offset = 0
		rest = t

		while (match(rest, /new[[:space:]]+[[:alnum:]_]+/)) {
			position = offset + RSTART
			call = substr(rest, RSTART, RLENGTH)
			offset += RSTART + RLENGTH - 1
			rest = substr(rest, RSTART + RLENGTH)

			sub(/^new[[:space:]]+/, "", call)

			before = (position > 1) ? substr(t, position - 1, 1) : ""

			if (((before == "") || (before !~ /[[:alnum:]_$.]/)) && (call in inner_classes)) {
				return 1
			}
		}

		offset = 0
		rest = t

		while (match(rest, /[[:alnum:]_]+[[:space:]]*\(/)) {
			position = offset + RSTART
			call = substr(rest, RSTART, RLENGTH)
			offset += RSTART + RLENGTH - 1
			rest = substr(rest, RSTART + RLENGTH)

			sub(/[[:space:]]*\($/, "", call)

			before = (position > 1) ? substr(t, position - 1, 1) : ""

			if (((before != "") && (before ~ /[[:alnum:]_$.@]/)) || (call ~ /^(assert|catch|for|if|return|switch|synchronized|throw|try|while)$/)) {
				continue
			}

			preceding = substr(t, 1, position - 1)

			sub(/[[:space:]]+$/, "", preceding)

			if ((preceding ~ /[^[:alnum:]_]new$/) || (preceding ~ /\.[[:space:]]*<[^()]*>$/)) {
				continue
			}

			if (!(call in static_methods) || (call in instance_methods)) {
				return 1
			}
		}

		return 0
	}

	function is_movable(a, b,    l, text) {
		if (!plain[b] || (variable[a] == variable[b])) {
			return 0
		}

		text = ""

		for (l = body_start; l < start[b]; l++) {
			text = text lines[l] "\n"
		}

		if (is_reassigned(blank_literals(text), name[b])) {
			return 0
		}

		if (has_instance_access(value[a])) {
			return 0
		}

		if ((substr(variable[b], 1, 1) == "_") && find_token(blank_literals(value[a]), variable[b], "[[:alnum:]_$.]", "[[:alnum:]_$]")) {
			return 0
		}

		return 1
	}

	function is_reassigned(text, parameter,    after, before, offset, position, rest) {
		offset = 0

		while ((position = index(substr(text, offset + 1), parameter)) > 0) {
			offset += position

			before = (offset > 1) ? substr(text, offset - 1, 1) : ""
			rest = substr(text, offset + length(parameter))

			if ((before == "") || (before !~ /[[:alnum:]_$.]/)) {
				sub(/^[[:space:]]+/, "", rest)

				if ((rest ~ /^(=|[-+*\/%&|^]=|<<=|>>>?=)/) && (rest !~ /^==/)) {
					return 1
				}

				if ((rest ~ /^[+][+]/) || (rest ~ /^--/)) {
					return 1
				}
			}

			after = substr(text, offset + length(parameter), 1)

			if ((after == "") || (after !~ /[[:alnum:]_$]/)) {
				before = substr(text, 1, offset - 1)

				sub(/[[:space:]]+$/, "", before)

				if ((before ~ /[+][+]$/) || (before ~ /--$/)) {
					return 1
				}
			}
		}

		return 0
	}

	function statement_end(k,    c, l, level, line, n, p, q) {
		level = 0

		for (l = k; l <= NR; l++) {
			line = lines[l]
			n = length(line)
			p = 1

			while (p <= n) {
				c = substr(line, p, 1)

				if ((c == "\"") || (c == squote)) {
					if (substr(line, p, 3) == "\"\"\"") {
						return -1
					}

					q = p + 1

					while ((q <= n) && (substr(line, q, 1) != c)) {
						if (substr(line, q, 1) == "\\") {
							q++
						}

						q++
					}

					if (q > n) {
						return -1
					}

					p = q
				}
				else if ((substr(line, p, 2) == "//") || (substr(line, p, 2) == "/*")) {
					return -1
				}
				else if ((c == "(") || (c == "[") || (c == "{")) {
					level++
				}
				else if ((c == ")") || (c == "]") || (c == "}")) {
					level--

					if (level < 0) {
						return -1
					}
				}
				else if ((c == ";") && (level == 0)) {
					if (p == n) {
						return l
					}

					return -1
				}

				p++
			}
		}

		return -1
	}

	BEGIN {
		squote = sprintf("%c", 39)
	}

	{
		lines[NR] = $0
	}

	END {
		for (i = 1; i <= NR; i++) {
			line = lines[i]

			if (line ~ /^import static .*;$/) {
				declared = line

				sub(/;$/, "", declared)
				sub(/^.*\./, "", declared)

				static_methods[declared] = 1

				continue
			}

			if (match(line, /^[[:space:]]*((public|protected|private|static|final|abstract|sealed|non-sealed|strictfp)[[:space:]]+)*(class|enum|interface|record)[[:space:]]+[[:alnum:]_$]+/)) {
				declared = substr(line, RSTART, RLENGTH)

				sub(/^.*[[:space:]]/, "", declared)

				class_names[declared] = 1

				if ((line ~ /^[[:space:]]/) && (substr(line, 1, RLENGTH) !~ /(^|[[:space:]])static[[:space:]]/)) {
					inner_classes[declared] = 1
				}

				continue
			}

			if (match(line, /^\t+([[:alpha:]][[:alnum:]_$<>,.?\[\] ]*[[:space:]])?[[:alpha:]_$][[:alnum:]_$]*\(/) && (line !~ /^\t+(return|new|throw|else|case|yield)[[:space:](]/)) {
				declared = substr(line, 1, RLENGTH - 1)

				sub(/^.*[^[:alnum:]_$]/, "", declared)

				if (line ~ /^\t+([[:alpha:]]+[[:space:]]+)*static[[:space:]]/) {
					static_methods[declared] = 1
				}
				else if (line ~ /^\t+((public|protected|private|final|synchronized|abstract|default|native)[[:space:]]+)*[[:alpha:]_$][[:alnum:]_$<>,.?\[\] ]*[[:space:]]+[[:alpha:]_$][[:alnum:]_$]*\(/) {
					instance_methods[declared] = 1
				}
			}
		}

		for (i = 1; i <= NR; i++) {
			if (!match(lines[i], /^\t+((public|protected|private)[[:space:]]+)?[[:alpha:]_$][[:alnum:]_$]*\(/)) {
				continue
			}

			constructor_name = substr(lines[i], 1, RLENGTH - 1)

			sub(/^.*[^[:alnum:]_$]/, "", constructor_name)

			if (!(constructor_name in class_names)) {
				continue
			}

			indent = lines[i]

			sub(/[^\t].*$/, "", indent)

			signature = lines[i]
			j = i

			while ((signature !~ /\{[[:space:]]*$/) && (signature !~ /;[[:space:]]*$/) && (j < NR)) {
				j++
				signature = signature "\n" lines[j]
			}

			if (lines[j] !~ /\{$/) {
				continue
			}

			sub(/^[^(]*\(/, "", signature)

			depth = 0
			parameter_count = 0
			piece = ""

			split("", parameter_index)

			for (c = 1; c <= length(signature); c++) {
				character = substr(signature, c, 1)

				if ((character == "(") || (character == "<")) {
					depth++
				}
				else if (character == ">") {
					depth--
				}
				else if (character == ")") {
					if (depth == 0) {
						break
					}

					depth--
				}

				if ((character == ",") && (depth == 0)) {
					parameter_name = piece

					sub(/[^[:alnum:]_$]+$/, "", parameter_name)
					sub(/^.*[^[:alnum:]_$]/, "", parameter_name)

					if (parameter_name != "") {
						parameter_index[parameter_name] = parameter_count++
					}

					piece = ""
				}
				else {
					piece = piece character
				}
			}

			parameter_name = piece

			sub(/[^[:alnum:]_$]+$/, "", parameter_name)
			sub(/^.*[^[:alnum:]_$]/, "", parameter_name)

			if (parameter_name != "") {
				parameter_index[parameter_name] = parameter_count++
			}

			i = j

			if (parameter_count == 0) {
				continue
			}

			body_indent = indent "\t"
			body_start = j + 1
			k = body_start

			while ((k <= NR) && (lines[k] == "")) {
				k++
			}

			if ((k <= NR) && ((index(lines[k], body_indent "super(") == 1) || (index(lines[k], body_indent "this(") == 1))) {
				k = statement_end(k)

				if (k < 0) {
					continue
				}

				k++
			}

			bail = 0
			count = 0

			while (1) {
				while ((k <= NR) && (lines[k] == "")) {
					k++
				}

				if ((k > NR) || (index(lines[k], body_indent) != 1) || (substr(lines[k], length(body_indent) + 1) !~ /^(_|this\.)[[:alnum:]_]+ =([[:space:]]|$)/)) {
					break
				}

				last = statement_end(k)

				if (last < 0) {
					bail = 1

					break
				}

				statement = lines[k]

				for (l = k + 1; l <= last; l++) {
					statement = statement "\n" lines[l]
				}

				statement = substr(statement, length(body_indent) + 1)

				count++

				prefix = (substr(statement, 1, 1) == "_") ? "_" : "this."

				name[count] = substr(statement, length(prefix) + 1)

				sub(/ =.*$/, "", name[count])

				value[count] = substr(statement, length(prefix) + length(name[count]) + 2)
				variable[count] = (prefix == "_") ? ("_" name[count]) : name[count]
				start[count] = k
				key[count] = parameter_count

				if ((name[count] in parameter_index) && find_token(value[count], name[count], "[[:alnum:]_]", "[[:alnum:]_]")) {
					key[count] = parameter_index[name[count]]
				}

				trimmed = substr(value[count], 2, length(value[count]) - 2)

				gsub(/^[[:space:]]+|[[:space:]]+$/, "", trimmed)

				plain[count] = (key[count] < parameter_count) && (trimmed == name[count])

				k = last + 1
			}

			if (bail) {
				continue
			}

			derived = 0
			first_derived = 0
			moved = 0

			split("", crossing)

			for (b = 1; b <= count; b++) {
				if (key[b] == parameter_count) {
					derived++

					if (first_derived == 0) {
						first_derived = b
					}

					continue
				}

				for (a = 1; a < b; a++) {
					if (key[a] != parameter_count) {
						continue
					}

					if (!is_movable(a, b)) {
						bail = 1

						break
					}

					crossing[b] = 1
					moved = 1
				}

				if (bail) {
					break
				}
			}

			if (bail || !moved) {
				continue
			}

			for (b = 1; b <= count; b++) {
				if (b in crossing) {
					last = statement_end(start[b])

					print start[b], start[first_derived], last
				}
			}
		}
	}
'

FINDINGS=$(
	bash "${SKILL_DIR}/select_paths.sh" "${MERGE_BASE}" "${VALIDATION_FILE}" | while IFS= read -r FILE
	do
		[[ -f ${FILE} ]] || continue

		ADDED=$(
			git diff --unified=0 "${MERGE_BASE}...HEAD" -- "${FILE}" \
				| awk '
					/^@@/ {
						size = split(substr($3, 2), range, ",")

						count = (size > 1) ? range[2] : 1

						for (i = 0; i < count; i++) {
							print range[1] + i
						}
					}
				'
		)

		[[ -n ${ADDED} ]] || continue

		awk "${SCAN}" "${FILE}" | while read -r LINE FIRST LAST
		do
			if awk -v first="${FIRST}" -v last="${LAST}" '
				($1 >= first) && ($1 <= last) {
					found = 1
				}

				END {
					exit !found
				}
			' <<< "${ADDED}"
			then
				echo "${FILE}:${LINE}: parameter-assignment"
			fi
		done
	done
)

printf '%s' "${FINDINGS}"
```

**Judge this from `${FINDINGS}` and never from the exit status**, which carries no verdict in either direction. The loop's status is whatever its last iteration happened to leave behind, so it reports on the diff's last file rather than on the diff.

Run the loop from `${REPO_ROOT}`. The changed paths are relative to the repository root, so from any directory below it, every file test fails and the check passes without scanning anything.

Use `while read` rather than a `for` over an unquoted substitution, so a path holding whitespace stays one file rather than splitting into several.

When `${FINDINGS}` is empty, the branch leaves no parameter assignment below another field assignment, so the validation passes.

Otherwise, judge each line. The command treats a method as static when any class in the file declares it static, while Source Formatter reads only the class that declares the constructor. For each line, check every method that an assignment above it calls without a qualifier. When such a method is not a static method of the constructor's class or a static import, the constructor stays as it is and the line is not a finding. Every other line is a finding.

When any line is a finding, the validation fails. Report the message below to the developer with one row for each finding, giving the path and the line as the finding prints them, and return it as the failure note.

```markdown
**A constructor assigns a parameter to its field after another field assignment.** Move each assignment such as `_name = name;` above the other assignments at the start of the constructor, in the order of the parameters, and leave one blank line before the other assignments.

| File | Line |
| --- | --- |
| <file> | <line> |
```

## Time Estimate

~5-20 sec (static, no build).