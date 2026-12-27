# Broken Paths

Catches a page, an MVC command, or a file of a portlet that the code names and that does not exist. Nothing fails at compile time: the user finds the broken path as an empty portlet, a page that says it cannot be found, an action that does nothing, or a missing icon. The check compares the whole tree of the branch with the whole tree of the merge base, not only the changed lines, because a branch that moves, renames, or deletes a page or a command breaks files it never touches. It reports each of these that the branch has and the merge base does not:

- **page:** A string literal that is a whole JSP path, such as `"/view.jsp"`, and that exists in no module, neither in its `META-INF/resources` nor in the docroot of `portal-web`, there also below `/html`. A file named by `<%@ include file="..." %>` with a relative path counts too.
- **page:** A page that an MVC command names for its portlet and that a module of the portlet does not have. `MVCPortlet` takes the page from the module of the portlet, not from the module of the command. So a page returned by an `MVCRenderCommand`, or set as the render parameter `mvcPath` or `jspPage`, must exist in every module that registers a `Portlet` with the same `jakarta.portlet.name`. A page that a command or a portlet includes itself, with `include("/view.jsp"` or `getRequestDispatcher("/view.jsp")`, must exist in its own module or in the one that its `osgi.web.symbolicname` names.
- **page:** A page that an MVC command names and that is not below the template path of its portlet, when the portlet sets one. `MVCPortlet` refuses such a page.
- **page:** A page that `<liferay-util:include>` names without the attribute `servletContext` and that `portal-web` does not have. Without this attribute the tag looks only there.
- **command:** An MVC command name that starts with a slash and that no component registers as its `mvc.command.name`.
- **file:** A CSS, JavaScript, or icon path in the properties of a portlet component that does not exist in its own module or, for `/o/<context>/...`, in the module with that `Web-ContextPath`.

## Source Formatter Candidate

This validation stands in for a Source Formatter check. Source Formatter catches the same code at format time and in CI without a pr-check run, so the check is the intended home of this rule, and this validation is the guard until it lands. When the check lands in `modules/util/source-formatter`, delete this file and its entry in `SKILL.md`.

- Check: `BrokenPathCheck`
- Source Formatter pull request: TBD
- Ticket: TBD

## Match

`(^|/)bnd\.bnd$|\.(css|gif|ico|java|js|jsp|jspf|jsx|png|scss|svg|ts|tsx)$ &! ^(modules/sdk|modules/test|modules/third-party|workspaces)/`

## Command

This check is static and needs no build. It reads the two trees from Git, never the working directory, and scans the merge base only when the branch has a broken path at all.

A literal split with `+` over several lines counts as one literal. The check cannot see a path that is joined with a variable, a path in a constant that is used elsewhere, or a command name that does not start with a slash. It leaves out:

- Tests, and everything under `modules/sdk`, `modules/third-party`, `modules/util/source-formatter`, and `workspaces`.
- Everything under `portal-impl/src/com/liferay/portal/deploy`, which names pages inside the WAR file it deploys.
- Tag classes, in a `taglib` package, because a theme can supply the page of a tag. See `IncludeTag.themeResourceExists`.
- Names that end in `-ext.jsp`, `-test.jsp`, or `.portal.jsp`, which other code adds, a literal passed to `contains`, `endsWith`, or `startsWith`, and the parameter `remoteMVCPath`, whose page is on another server.

A stylesheet also counts under the name of its `.scss` source, and a script under the name of its `.ts`, `.tsx`, `.jsx`, or `.es.js` source. Each finding prints as `<path>:<line>: <kind>: <broken path> <where it is missing>`.

```bash
SCAN='
	BEGIN {
		RS = "\001"

		command_regexes[1] = "\"/[^\"]+\"[ \t\n]*,[ \t\n]*[A-Za-z0-9_.]*ActionRequest\\.ACTION_NAME"
		command_regexes[2] = "ACTION_NAME[ \t\n]*,[ \t\n]*\"/[^\"]+\""
		command_regexes[3] = "actionURL[ \t\n][^>]*name=\"/[^\"<]+\""
		command_regexes[4] = "mvcRenderCommandName\"[ \t\n]*,?[ \t\n]*(value=)?[ \t\n]*\"/[^\"<$]+\""
		command_regexes[5] = "resourceURL[ \t\n][^>]*id=\"/[^\"<]+\""
		command_regexes[6] = "set(ActionName|MVCRenderCommandName|ResourceID)\\([ \t\n]*\"/[^\"]+\""
	}

	function add_file(module, path) {
		files[path] = 1
		module_files[module, path] = 1
	}

	function get_line(position, prefix) {
		prefix = substr(text, 1, position - 1)

		return gsub(/[\n\002]/, "", prefix)
	}

	function get_module(path, position) {
		position = index(path, "/src/main/")

		if (position == 0) {
			position = index(path, "/")
		}

		return substr(path, 1, position - 1)
	}

	function get_quoted(s) {
		match(s, /"\/[^"]*"/)

		s = substr(s, RSTART + 1, RLENGTH - 2)

		gsub(/\002/, "", s)

		return s
	}

	function get_symbolic_names(s, symbolic_names) {
		s = text
		symbolic_names = ""

		while (match(s, /osgi\.web\.symbolicname=[A-Za-z0-9_.\002]+/)) {
			symbolic_names = symbolic_names " " substr(s, RSTART + 22, RLENGTH - 22)

			s = substr(s, RSTART + RLENGTH)
		}

		gsub(/\002/, "", symbolic_names)

		return symbolic_names
	}

	function has_path(path) {
		return ((("html" path) in files) || (substr(path, 2) in files))
	}

	function read_commands(i, match_text, name, offset, position, s) {
		s = text

		if (file ~ /\.java$/) {
			while (match(s, /"mvc\.command\.name(=|",[ \t\n]*")[^"]+"/)) {
				name = substr(s, RSTART + 1, RLENGTH - 2)

				s = substr(s, RSTART + RLENGTH)

				sub(/^mvc\.command\.name(=|",[ \t\n]*")/, "", name)
				gsub(/\002/, "", name)

				commands[name] = 1
			}
		}

		for (i = 1; i in command_regexes; i++) {
			offset = 0
			s = text

			while (match(s, command_regexes[i])) {
				match_text = substr(s, RSTART, RLENGTH)
				position = offset + RSTART

				offset += RSTART + RLENGTH - 1
				s = substr(s, RSTART + RLENGTH)

				if (substr(s, 1, 30) ~ /^[ \t\n]*\+/) {
					continue
				}

				rows[++rows_count] = "command\t" file "\t" get_line(position) "\t" get_quoted(match_text)
			}
		}
	}

	function read_component(count, name, names_text, parts, s, simple_name, template_path) {
		if (index(text, "jakarta.portlet.name=") == 0) {
			return
		}

		if (match(text, /service[ \t\n]*=[ \t\n]*(\{[^}]*\}|[A-Za-z0-9_.]+\.class)/)) {
			service = substr(text, RSTART, RLENGTH)

			sub(/^service[ \t\n]*=[ \t\n]*/, "", service)
		}

		s = text

		while (match(s, /"jakarta\.portlet\.name=("[ \t\n]*\+[ \t\n]*[A-Za-z0-9_.]+|[A-Za-z0-9_\002-]+")/)) {
			name = substr(s, RSTART + 22, RLENGTH - 22)

			s = substr(s, RSTART + RLENGTH)

			if (sub(/"$/, "", name)) {
				gsub(/\002/, "", name)
			}
			else {
				gsub(/[" \t\n+]/, "", name)

				count = split(name, parts, ".")

				if (count == 1) {
					if (match(text, "[ \t]" name "[ \t\n]*=[ \t\n]*\"[^\"]+\"")) {
						name = substr(text, RSTART, RLENGTH - 1)

						sub(/^[^"]*"/, "", name)
						gsub(/\002/, "", name)
					}
				}
				else {
					simple_name = parts[count - 1]

					if (match(text, "\nimport [A-Za-z0-9_.]+\\." simple_name ";")) {
						name = substr(text, RSTART + 8, RLENGTH - 9) "#" parts[count]
					}
					else {
						name = package_name "." simple_name "#" parts[count]
					}
				}
			}

			portlet_names = portlet_names " " name
		}

		portlet = service ~ /(^|[ \t\n{,])([A-Za-z0-9_]+\.)*Portlet\.class/

		if (portlet) {
			template_path = "/"

			if (match(text, /"jakarta\.portlet\.init-param\.template-path=[^"]*"/)) {
				template_path = substr(text, RSTART + 42, RLENGTH - 43)

				sub(/^\/META-INF\/resources/, "", template_path)
			}

			portlet_modules[++portlet_modules_count] = module "\t" portlet_names "\t" template_path
		}
	}

	function read_constants(class_name, name, s, value) {
		class_name = file

		sub(/^.*\//, "", class_name)
		sub(/\.java$/, "", class_name)

		s = text

		while (match(s, /String[ \t\n]+[A-Za-z0-9_]+[ \t\n]*=[ \t\n]*"[^"]*";/)) {
			name = substr(s, RSTART + 6, RLENGTH - 8)

			s = substr(s, RSTART + RLENGTH)

			value = name

			sub(/^[^"]*"/, "", value)
			gsub(/\002/, "", value)

			sub(/[ \t\n]*=.*$/, "", name)
			sub(/^[ \t\n]+/, "", name)

			constants[package_name "." class_name "#" name] = value
		}
	}

	function read_include_tags(name, offset, position, s, tag) {
		offset = 0
		s = text

		while (match(s, /<liferay-util:include([ \t\n]+[A-Za-z]+=("[^"]*"|\047[^\047]*\047))+/)) {
			position = offset + RSTART
			tag = substr(s, RSTART, RLENGTH)

			offset += RSTART + RLENGTH - 1
			s = substr(s, RSTART + RLENGTH)

			if ((tag ~ /[ \t\n]servletContext=/) || !match(tag, /[ \t\n]page="\/[A-Za-z0-9_.\/-]+\.jspf?"/)) {
				continue
			}

			name = substr(tag, RSTART + 7, RLENGTH - 8)

			if ((name !~ /(-(ext|test)|\.portal)\.jsp$/) && has_path(name) && !(("portal-web", substr(name, 2)) in module_files)) {
				report(file, "page", get_line(position + RSTART), name, "is not in portal-web, the tag has no servletContext")
			}
		}
	}

	function read_pages(before, name, offset, position, s) {
		offset = 0
		s = text

		while (match(s, /"\/[A-Za-z0-9_.\/\002-]*\.jspf?"/)) {
			name = substr(s, RSTART, RLENGTH)
			position = offset + RSTART

			offset += RSTART + RLENGTH - 1
			s = substr(s, RSTART + RLENGTH)

			name = get_quoted(name)

			before = substr(text, (position > 160) ? position - 160 : 1, (position > 160) ? 160 : position - 1)

			gsub(/[ \t\n\002]+/, " ", before)
			sub(/ $/, "", before)

			if ((before ~ /\+$/) || (substr(s, 1, 30) ~ /^[ \t\n]*\+/)) {
				continue
			}

			if (((file ~ /\.java$/) && (file ~ /\/taglib\//)) || (name ~ /(-(ext|test)|\.portal)\.jsp$/) || (before ~ /((contains|endsWith|startsWith)\(|remoteMVCPath",)$/)) {
				continue
			}

			if (!has_path(name)) {
				report(file, "page", get_line(position), name, "is in no module")

				continue
			}

			if (!portlet && (service !~ /MVC/)) {
				continue
			}

			if (((before ~ /return$/) && (text ~ /implements[ \t\n]+[^{]*MVCRenderCommand/)) || (before ~ /[sS]etRenderParameter\( ?"(jspPage|mvcPath)",$/)) {
				rows[++rows_count] = "portlet\t" file "\t" get_line(position) "\t" name "\t" portlet_names
			}
			else if (before ~ /(^|[^A-Za-z0-9_])include\($/) {
				rows[++rows_count] = "own\t" file "\t" get_line(position) "\t" name "\t\t" get_symbolic_names()
			}
			else if (before ~ /equestDispatcher\(( ?[A-Za-z0-9_.]+,)?$/) {
				rows[++rows_count] = "own\t" file "\t" get_line(position) "\t" name "\t" portlet_names "\t" get_symbolic_names()
			}
		}
	}

	function read_portlet_files(name, offset, position, s) {
		offset = 0
		s = text

		while (match(s, /"com\.liferay\.portlet\.((footer|header)-(portal|portlet)-(css|javascript)|icon)=\/[^"]+"/)) {
			name = substr(s, RSTART, RLENGTH - 1)
			position = offset + RSTART

			offset += RSTART + RLENGTH - 1
			s = substr(s, RSTART + RLENGTH)

			if (substr(s, 1, 30) ~ /^[ \t\n]*\+/) {
				continue
			}

			sub(/^[^=]*=/, "", name)
			gsub(/\002/, "", name)

			rows[++rows_count] = "file\t" file "\t" get_line(position) "\t" name
		}
	}

	function read_relative_includes(folder, name, offset, s) {
		folder = file

		if (!sub(/^.*\/META-INF\/resources\//, "/", folder)) {
			sub(/^.*\/docroot\//, "/", folder)
		}

		sub(/[^\/]*$/, "", folder)

		offset = 0
		s = text

		while (match(s, /<%@[ \t\n]*include[ \t\n]+file="[^"\/][^"]*"/)) {
			name = substr(s, RSTART, RLENGTH - 1)

			sub(/^[^"]*"/, "", name)

			name = folder name

			while (sub(/\/[^\/]+\/\.\.\//, "/", name)) {
			}

			if (!has_path(name)) {
				report(file, "page", get_line(offset + RSTART), name, "is in no module")
			}

			offset += RSTART + RLENGTH - 1
			s = substr(s, RSTART + RLENGTH)
		}
	}

	function report(file, kind, line, name, note) {
		print file "\t" line "\t" kind "\t" name "\t" note
	}

	NR == 1 {
		next
	}

	NR == 2 {
		count = split($0, paths, "\n")

		for (i = 1; i <= count; i++) {
			path = paths[i]

			if (!match(path, /\/src\/main\/resources\/META-INF\/resources\/|\/docroot\/|\/src\/main\/webapp\//)) {
				continue
			}

			module = substr(path, 1, RSTART - 1)
			name = substr(path, RSTART + RLENGTH)

			add_file(module, name)

			if (name ~ /\.scss$/) {
				sub(/\.scss$/, ".css", name)

				add_file(module, name)

				if (gsub(/\/_/, "/", name)) {
					add_file(module, name)
				}
			}
			else if (sub(/(\.es\.js|\.jsx|\.tsx?)$/, ".js", name)) {
				add_file(module, name)
			}
		}

		next
	}

	{
		position = index($0, "\n")

		file = substr($0, 1, position - 1)
		module = get_module(file)
		text = substr($0, position)

		if (file ~ /bnd\.bnd$/) {
			sub(/\/[^\/]*$/, "", file)

			if (match(text, /\nBundle-SymbolicName:[ \t]*[A-Za-z0-9_.]+/)) {
				name = substr(text, RSTART, RLENGTH)

				sub(/^[^:]*:[ \t]*/, "", name)

				symbolic_name_modules[name] = file
			}

			if (match(text, /\nWeb-ContextPath:[ \t]*\/?[A-Za-z0-9_.-]+/)) {
				name = substr(text, RSTART, RLENGTH)

				sub(/^[^:]*:[ \t]*\/?/, "", name)

				context_modules[name] = file
			}

			next
		}

		portlet = 0
		portlet_names = ""
		service = ""

		if (file ~ /\.java$/) {
			gsub(/"[ \t]*\+[ \t]*\n[ \t]*"/, "\002", text)

			package_name = ""

			if (match(text, /\npackage [A-Za-z0-9_.]+;/)) {
				package_name = substr(text, RSTART + 9, RLENGTH - 10)
			}

			if (file ~ /Keys\.java$/) {
				read_constants()
			}

			read_component()
			read_portlet_files()
		}
		else {
			read_include_tags()
			read_relative_includes()
		}

		read_commands()
		read_pages()
	}

	END {
		for (i = 1; i <= portlet_modules_count; i++) {
			split(portlet_modules[i], fields, "\t")

			count = split(fields[2], names, " ")

			for (j = 1; j <= count; j++) {
				name = (names[j] in constants) ? constants[names[j]] : names[j]

				if (fields[3] ~ /^\/./) {
					template_paths[name] = fields[3]
				}

				if (!((name, fields[1]) in portlets)) {
					portlets[name, fields[1]] = 1

					name_modules[name] = name_modules[name] " " fields[1]
				}
			}
		}

		for (i = 1; i <= rows_count; i++) {
			split(rows[i], fields, "\t")

			file = fields[2]
			path = fields[4]

			module = get_module(file)
			name = substr(path, 2)

			if (fields[1] == "command") {
				if (!(path in commands)) {
					report(file, "command", fields[3], path, "is not registered")
				}

				continue
			}

			if (fields[1] == "file") {
				if (path ~ /^\/o\/[^\/]+\//) {
					split(path, parts, "/")

					name = substr(path, length(parts[3]) + 5)

					module = context_modules[parts[3]]
				}

				if (!((module, name) in module_files)) {
					report(file, "file", fields[3], path, "is not in " ((module == "") ? "any module" : module))
				}

				continue
			}

			missing = ""
			modules = ""
			template_path = ""

			count = split(fields[5], names, " ")

			for (j = 1; j <= count; j++) {
				if (names[j] in constants) {
					names[j] = constants[names[j]]
				}

				modules = modules " " name_modules[names[j]]

				if ((names[j] in template_paths) && (index(path, template_paths[names[j]]) != 1)) {
					template_path = template_paths[names[j]]
				}
			}

			count = split(modules, names, " ")

			for (j = 1; j <= count; j++) {
				if (!((names[j], name) in module_files) && (index(missing " ", " " names[j] " ") == 0)) {
					missing = missing " " names[j]
				}
			}

			if (fields[1] == "portlet") {
				if (missing != "") {
					report(file, "page", fields[3], path, "is not in" missing)
				}
				else if (template_path != "") {
					report(file, "page", fields[3], path, "is not below the template path " template_path)
				}

				continue
			}

			if (((module, name) in module_files) || ((count > 0) && (missing == ""))) {
				continue
			}

			found = 0

			count = split(fields[6], names, " ")

			for (j = 1; j <= count; j++) {
				if ((symbolic_name_modules[names[j]], name) in module_files) {
					found = 1
				}
			}

			if (!found) {
				report(file, "page", fields[3], path, "is not in " module)
			}
		}
	}
'

function _find_broken_paths {
	{
		printf '\001'

		git -c core.quotePath=false ls-tree --name-only -r "${1}"

		git \
			-c core.quotePath=false \
			grep \
			--extended-regexp \
			--files-with-matches \
			-e '\.jspf?"' \
			-e '^(Bundle-SymbolicName|Web-ContextPath):' \
			-e 'ACTION_NAME|actionURL|resourceURL|MVCRenderCommandName|mvcRenderCommandName|setActionName|setResourceID' \
			-e 'class [A-Za-z]+Keys ' \
			-e 'com\.liferay\.portlet\.(footer|header|icon)|jakarta\.portlet\.name=|mvc\.command\.name' \
			-e 'include file="' \
			"${1}" \
			-- \
			'*.java' \
			'*.jsp' \
			'*.jspf' \
			'*bnd.bnd' | \
			command grep \
				--extended-regexp \
				--invert-match \
				--regexp='^[^:]*:(learn-resources|modules/sdk|modules/test|modules/third-party|modules/util/source-formatter|portal-impl/src/com/liferay/portal/deploy|tools|workspaces)/.*\.(java|jspf?)$' \
				--regexp='/(archetype-resources|node_modules|project-templates|samples?|src/test|src/testFunctional|src/testIntegration|test/integration|test/unit)/.*\.(java|jspf?)$' | \
			sed -e 's/^[^:]*:\(.*\)$/& \1/' | \
			git cat-file --batch="$(printf '\001')%(rest)"
	} | awk "${SCAN}" | LC_ALL=C sort --field-separator="$(printf '\t')" --key=1,1 --key=2,2n
}

FINDINGS=$(
	HEAD_BROKEN_PATHS=$(_find_broken_paths HEAD)

	if [[ ! -z ${HEAD_BROKEN_PATHS} ]]
	then
		{
			_find_broken_paths "${MERGE_BASE}"

			echo "HEAD"
			echo "${HEAD_BROKEN_PATHS}"
		} | awk -F '\t' '
			$0 == "HEAD" {
				head = 1

				next
			}

			{
				key = $1 "\t" $3 "\t" $4 "\t" $5
			}

			!head {
				counts[key]++

				next
			}

			counts[key] > 0 {
				counts[key]--

				next
			}

			{
				print $1 ":" $2 ": " $3 ": " $4 " " $5
			}
		'
	fi
)

printf '%s' "${FINDINGS}"
```

**Judge this from `${FINDINGS}` and never from the exit status**, which carries no verdict in either direction. The status is whatever the last command happened to leave behind.

Run the command from `${REPO_ROOT}`, because `git grep` searches only the directory it runs in and below.

When `${FINDINGS}` is empty and the command printed nothing to standard error, the branch adds no broken path, so the validation passes.

Otherwise, check each printed line before calling it a finding. The line can be in a file the branch does not touch: look for the change that moved, renamed, or deleted the page, the command, or the file, or that moved the portlet to another module. A line is not a finding when the branch only moves or renames a file that already had the broken path. Every other line is a finding.

When any line is a finding, the validation fails. Report the message below to the developer with one row for each finding, giving the path, the line, the kind, the broken path, and where it is missing as the finding prints them, and return it as the failure note.

```markdown
**The code names a page, a command, or a file that does not exist.** Each line below names a path that the branch breaks. Correct the path, or restore what it points to, and update every file that still names something the branch moved, renamed, or deleted, before requesting review. For additional questions, use #t-core-infrastructure on Slack.

| File | Line | Kind | Broken Path | Missing |
| --- | --- | --- | --- | --- |
| <file> | <line> | <kind> | <path> | <where> |
```

## Time Estimate

~5-15 sec (static, no build).