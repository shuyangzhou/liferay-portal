# Unused Internal Classes

Flags a class that the branch leaves unused in an internal package. A top level type in an internal (private) package of a module can only be reached from its own module, from a fragment of that module, or through its fully qualified name, so a type that nothing names is dead code. It happens when a change removes the last code that used the type and leaves the type behind, or adds a type that nothing uses yet.

Only the types the branch adds or orphans are findings. A type that was already unused before the branch is not the branch's doing and does not fail it.

In a production module, a reference from test code does not count. A class that only its own tests use is dead code, and its tests go with it. Test code is any path under `src/test` or `src/testIntegration`, in a `-test` or `-test-util` module, or under `modules/test`. In a test module, every reference counts.

## Source Formatter Candidate

This validation stands in for a Source Formatter check. Source Formatter catches the same code at format time and in CI without a pr-check run, so the check is the intended home of this rule, and this validation is the guard until it lands. When the check lands in `modules/util/source-formatter`, delete this file and its entry in `SKILL.md`.

- Check: `JavaUnusedInternalClassCheck`, with its exceptions in `allowedUnusedClassNames`
- Source Formatter pull request: TBD
- Ticket: TBD

## Match

`^modules/ &! ^modules/third-party/`

The match leaves out `modules/third-party`, whose sources follow their upstream projects.

## Command

This check is static and needs no build. It takes every module that holds a changed path, the host of every such module that is a fragment, and lists the top level types under `src/main/java` of each in an internal package. It then looks for a reference to each type at `HEAD`:

- The simple name, as a whole word, in another file of the module or of one of its fragments.
- The fully qualified name, in dotted or slashed form, in another file anywhere in the repository. This covers imports from other modules, `META-INF/services` files, Spring XML, OSGi filters, and other string references.

A type without a reference by its simple name is skipped when it carries a class level annotation other than `@Deprecated` and `@SuppressWarnings`, since a framework registers it, as with `@Component`, or when it declares a `main` method. Only the remaining types are searched by their fully qualified name across the repository.

Every other type without a reference prints as `<path>: <reason>`. The reason is `added` when the type does not exist at the merge base, and `orphaned` when something referenced it at the merge base. A type that was already unreferenced at the merge base does not print.

The scan uses `command grep` so each file is searched by the system grep rather than the shell's `grep` wrapper, which some environments route to another tool with its own defaults.

```bash
function _has_reference {
	local file=${1}
	local test_code_regex=${2}

	shift 2

	git grep --files-with-matches --fixed-strings --word-regexp "${@}" \
		| sed -e "s#^${MERGE_BASE}:##" \
		| command grep --fixed-strings --invert-match --line-regexp --regexp="${file}" \
		| command grep --extended-regexp --invert-match --quiet --regexp="${test_code_regex}"
}

function _is_registered {
	awk -v name="${2}" '
		$0 ~ ("^(public |final |abstract |sealed |non-sealed )*(class|interface|enum|record|@interface) " name "([^[:alnum:]_$]|$)") {
			exit
		}

		/^@/ && !/^@(Deprecated|SuppressWarnings)([^[:alnum:]_]|$)/ {
			found = 1

			exit
		}

		END {
			exit !found
		}
	' "${1}" && return 0

	command grep --extended-regexp --quiet --regexp='static[[:space:]]+void[[:space:]]+main[[:space:]]*\(' "${1}"
}

FINDINGS=$(
	bash "${SKILL_DIR}/select_paths.sh" "${MERGE_BASE}" "${VALIDATION_FILE}" \
		| bash "${SKILL_DIR}/find_modules.sh" "${MERGE_BASE}" \
		| cut -d ' ' -f 1 \
		| sort -u \
		| while IFS= read -r MODULE
	do
		[[ -f ${MODULE}/bnd.bnd ]] || continue

		echo "${MODULE}"

		HOST=$(sed -e 's/^Fragment-Host:[[:space:]]*\([^;[:space:]]*\).*$/\1/p' -n "${MODULE}/bnd.bnd" | head --lines=1)

		if [[ ${HOST} =~ ^[[:alnum:]_.-]+$ ]]
		then
			git grep --extended-regexp --files-with-matches -e "^Bundle-SymbolicName:[[:space:]]*${HOST//./\\.}([;[:space:]]|$)" -- '*/bnd.bnd' | sed -e 's#/bnd\.bnd$##'
		fi
	done \
		| sort -u \
		| while IFS= read -r MODULE
	do
		SCOPE=("${MODULE}")

		BUNDLE_SYMBOLIC_NAME=$(sed -e 's/^Bundle-SymbolicName:[[:space:]]*\([^;[:space:]]*\).*$/\1/p' -n "${MODULE}/bnd.bnd" | head --lines=1)

		if [[ ${BUNDLE_SYMBOLIC_NAME} =~ ^[[:alnum:]_.-]+$ ]]
		then
			while IFS= read -r FRAGMENT
			do
				SCOPE+=("${FRAGMENT}")
			done < <(git grep --extended-regexp --files-with-matches -e "^Fragment-Host:[[:space:]]*${BUNDLE_SYMBOLIC_NAME//./\\.}([;[:space:]]|$)" -- '*/bnd.bnd' | sed -e 's#/bnd\.bnd$##')
		fi

		TEST_CODE_REGEX='/src/(test|testIntegration)/|-test/|-test-util/|^modules/test/'

		if [[ ${MODULE} == *-test ]] || [[ ${MODULE} == *-test-util ]] || [[ ${MODULE} == modules/test/* ]]
		then
			TEST_CODE_REGEX='^$'
		fi

		git ls-files -- "${MODULE}/src/main/java" \
			| command grep --extended-regexp --regexp='/internal(/[^/]+)*/[[:alnum:]_]+\.java$' \
			| command grep --invert-match --regexp='/package-info\.java$' \
			| while IFS= read -r FILE
		do
			NAME=$(basename "${FILE}" .java)

			_has_reference "${FILE}" "${TEST_CODE_REGEX}" -e "${NAME}" -- "${SCOPE[@]}" && continue

			_is_registered "${FILE}" "${NAME}" && continue

			FULL_CLASS_NAME=$(echo "${FILE#*/src/main/java/}" | sed -e 's/\.java$//' | tr / .)

			_has_reference "${FILE}" "${TEST_CODE_REGEX}" -e "${FULL_CLASS_NAME}" -e "${FULL_CLASS_NAME//.//}" && continue

			if ! git cat-file -e "${MERGE_BASE}:${FILE}" 2> /dev/null
			then
				echo "${FILE}: added"
			elif _has_reference "${FILE}" "${TEST_CODE_REGEX}" -e "${NAME}" "${MERGE_BASE}" -- "${SCOPE[@]}" ||
				 _has_reference "${FILE}" "${TEST_CODE_REGEX}" -e "${FULL_CLASS_NAME}" -e "${FULL_CLASS_NAME//.//}" "${MERGE_BASE}"
			then
				echo "${FILE}: orphaned"
			fi
		done
	done \
		| sort --unique
)

printf '%s' "${FINDINGS}"
```

**Judge this from `${FINDINGS}` and never from the exit status**, which carries no verdict in either direction. The loop's status is whatever its last iteration happened to leave behind, so a clean branch can exit nonzero and a branch with findings can exit zero.

Run the command from `${REPO_ROOT}`, with the branch checked out and the working tree clean. The scan reads the files of the working tree and compares their paths with the diff, which names every path from the repository root, so from any directory below it, no module is found and the check passes without reporting anything.

Use `while read` rather than a `for` over an unquoted substitution, so a path holding whitespace stays one file rather than splitting into several.

When `${FINDINGS}` is empty, the branch leaves no internal type unused, so the validation passes.

Otherwise, each line is a candidate. A candidate is not a finding when:

- Its fully qualified name is an entry of `source.check.JavaUnusedInternalClassCheck.allowedUnusedClassNames` in `source-formatter.properties`.
- Something loads it by a name it computes, such as a class name built from another class name and passed to `Class.forName` or a class loader. Read the code that builds the name and confirm that the computed name really is this type. The type then belongs in the property above, in the same branch.

Every other candidate is a finding, and the validation fails. Report the message below to the developer with one row for each finding and return it as the failure note.

```markdown
**The branch leaves a class unused in an internal package.** Nothing outside its own file and its own tests refers to it, and no framework registers it. Delete it in this branch, together with the tests that only exercise it. When the branch adds it ahead of its first use, add it together with that use instead. For additional questions, use #t-core-infrastructure on Slack.

| File | Reason |
| --- | --- |
| <file> | <added: new and unused, or orphaned: the branch removed its last reference> |
```

After deleting an orphaned type, run the validation again, since a type that only the deleted one used is orphaned in turn.

## Time Estimate

~5-60 sec (static, no build), about five seconds for every hundred internal types of the touched modules.