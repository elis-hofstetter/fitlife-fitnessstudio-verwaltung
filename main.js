// Relativer Pfad: Frontend und Backend laufen auf demselben Server,
// dadurch funktioniert die Anwendung unabhaengig von Host und Port.
var API = '/api';


$(function() {
	// beim laden mitglieder anzeigen
	loadMembers();
});

/////////////////////////////////////////////////////////
// Navigation der Seiten Member oder Membership
function showPage(name) {
	if (name === 'members') {
		$("#page-members").show();
		$("#page-memberships").hide();
		loadMembers();
	} else {
		$("#page-members").hide();
		$("#page-memberships").show();
		loadMembers();
		loadMemberships();
	}
}


////////////////////////////////////////////////////////////////////////////////////////////////////////////
// Funktionen Members
function loadMembers() {
	$.getJSON(API + '/members').done(handleMemberlistReply);
}

function handleMemberlistReply(members) {
	//console.log(members);

	$("#tblMembers tbody").empty();

	for ( let member of members ) {
		addMemberToTable(member);
	}

	// dropdown fuer memberships befuellen
	$("#ms-memberId").empty();
	for ( let member of members ) {
		$("#ms-memberId").append("<option value='" + member.id + "'>" + member.firstname + " " + member.lastname + "</option>");
	}
}
//Member in Tabelle einfügen
function addMemberToTable(member) {
	var status = member.active ? "Aktiv" : "Inaktiv";

	var newRow = "<tr>";
	newRow += "<td>" + member.id + "</td>";
	newRow += "<td>" + member.firstname + "</td>";
	newRow += "<td>" + member.lastname + "</td>";
	newRow += "<td>" + member.email + "</td>";
	newRow += "<td>" + status + "</td>";
	newRow += "<td>";
	newRow += "<button onclick='javascript:editMember(" + member.id + ")'>Bearbeiten</button>";
	newRow += "<button onclick='javascript:deleteMember(" + member.id + ")'>Löschen</button>";
	newRow += "</td>";
	newRow += "</tr>";

	$("#tblMembers tbody").append(newRow);
}

function editMember(id) {
	// alle members laden und den richtigen raussuchen
	$.getJSON(API + '/members').done(function(members) {
		for ( let member of members ) {
			if (member.id == id) {
				$("#member-form").show();
				$("#form-member-title").text("Mitglied bearbeiten");
				$("#member-id").val(member.id);
				$("#member-firstname").val(member.firstname);
				$("#member-lastname").val(member.lastname);
				$("#member-email").val(member.email);
				$("#member-active").val("" + member.active);
			}
		}
	});
}
//bei klick auf Neuer Member erfassen
function toggleMemberForm() {
	$("#member-form").toggle();
	resetMemberForm();
}
//abrechen
function cancelMemberForm() {
	$("#member-form").hide();
	resetMemberForm();
}
//Formular zurücksetzen, leeren
function resetMemberForm() {
	$("#form-member-title").text("Neues Mitglied erfassen");
	$("#member-id").val('');
	$("#member-firstname").val('');
	$("#member-lastname").val('');
	$("#member-email").val('');
	$("#member-active").val('true');
}

//Member speichern
function saveMember() {
	//Eingabe Werte aus dem Formular sammeln
	var id = $("#member-id").val();
	var member = {
		firstname: $("#member-firstname").val(),
		lastname:  $("#member-lastname").val(),
		email:     $("#member-email").val(),
		active:    $("#member-active").val() == 'true'
	};

	if (id) {
		// update
		$.ajax({
			type: "PUT",
			url: API + '/members/' + id,
			data: JSON.stringify(member),
			success: memberSaved,
			dataType: 'json',
			contentType: 'application/json',
			error: function(result) {
				alert("Fehler beim Speichern");
			}
		});
	} else {
		// neu erstellen
		$.ajax({
			type: "POST",
			url: API + '/members',
			data: JSON.stringify(member),
			success: memberSaved,
			dataType: 'json',
			contentType: 'application/json',
			error: function(result) {
				alert("Fehler beim Speichern");
			}
		});
	}
}
//speichert einen member
function memberSaved(response) {
	//console.log("member gespeichert");
	$("#msg").text("Mitglied gespeichert.").show();
	window.setTimeout(function() { $("#msg").hide(); }, 3000);//zeigt Mitglied gespeichert nachricht 3 sekunden an
	$("#member-form").hide();
	resetMemberForm();
	loadMembers();
}

//Member löschen
function deleteMember(id) {
	if (!confirm("Mitglied wirklich löschen?")) return;// wenn abbrechen gedrückt wird, stoppt es, ansonsten Anfrage an Backend und dann löschung

	$.ajax({
		type: "DELETE",
		url: API + '/members/' + id,
		success: memberDeleted,
		error: function(result) {//Fehlermeldung wenn etwas schiefgeht
			alert("Fehler beim Löschen");
		}
	});
}
//Nachricht bei Member löschen
function memberDeleted(response) {
	$("#msg").text("Mitglied gelöscht.").show();
	window.setTimeout(function() { $("#msg").hide(); }, 3000);//Meldung wie bei den uebrigen Aktionen ausblenden
	loadMembers();
}


/////////////////////////////////////////////////////////////////////////////////////////////
// Funktionen Memberships

//lädt alle Memberships aus backend
function loadMemberships() {
	$.getJSON(API + '/memberships').done(handleMembershiplistReply);
}

//wenn backend Memberships zurückschickt, leert es tabelle und befüllt sie neu
function handleMembershiplistReply(memberships) {
	//console.log(memberships);

	$("#tblMemberships tbody").empty();

	for ( let ms of memberships ) {
		addMembershipToTable(ms);
	}
}
//nimmt membership und fügt sie in tabelle ein
function addMembershipToTable(ms) {
	var status = ms.active ? "Aktiv" : "Inaktiv";
	var name = ms.member ? ms.member.firstname + " " + ms.member.lastname : "-";

	var newRow = "<tr>";
	newRow += "<td>" + ms.id + "</td>";
	newRow += "<td>" + name + "</td>";
	newRow += "<td>" + ms.type + "</td>";
	newRow += "<td>" + ms.price + "</td>";
	newRow += "<td>" + ms.startDate + "</td>";
	newRow += "<td>" + ms.endDate + "</td>";
	newRow += "<td>" + status + "</td>";
	newRow += "<td>";
	newRow += "<button onclick='javascript:editMembership(" + ms.id + ")'>Bearbeiten</button>";//damit bi button klick klar ist welche membership gemeint
	newRow += "<button onclick='javascript:deleteMembership(" + ms.id + ")'>Löschen</button>";//""
	newRow += "</td>";
	newRow += "</tr>";

	$("#tblMemberships tbody").append(newRow);//hängt an die tabelle an
}

function editMembership(id) {
	$.getJSON(API + '/memberships').done(function(memberships) {//alle memberships laden
		for ( let ms of memberships ) {
			if (ms.id == id) {//geht alle durch bis richtige id gefunden
				//console.log(ms);
				$("#membership-form").show();
				$("#form-ms-title").text("Membership bearbeiten");
				$("#ms-id").val(ms.id);
				if (ms.member) { $("#ms-memberId").val(ms.member.id); }//zugeordnetes Mitglied im Dropdown anzeigen
				$("#ms-type").val(ms.type);
				$("#ms-startDate").val(ms.startDate);
				$("#ms-endDate").val(ms.endDate);
				$("#ms-active").val("" + ms.active);
			}
		}
	});
}
//bei klick auf Neue Membership erfassen
function toggleMembershipForm() {
	$("#membership-form").toggle();
	resetMembershipForm();
}
//abbrechne von neuer Membership erfassen
function cancelMembershipForm() {
	$("#membership-form").hide();
	resetMembershipForm();
}
//zurücksetzen des Formulars auf Anfangszustand/ leerzustamd
function resetMembershipForm() {
	$("#form-ms-title").text("Neue Membership erfassen");
	$("#ms-id").val('');
	$("#ms-type").val('BASIC');
	$("#ms-startDate").val('');
	$("#ms-endDate").val('');
	$("#ms-active").val('true');
}
//membership speichern
function saveMembership() {
	var id = $("#ms-id").val();
	var memberId = $("#ms-memberId").val();
	var membership = {
		type:      $("#ms-type").val(),
		startDate: $("#ms-startDate").val(),
		endDate:   $("#ms-endDate").val(),
		active:    $("#ms-active").val() == 'true'
	};

	if (id) {
		// update bestehende membership
		$.ajax({
			type: "PUT",
			url: API + '/memberships/' + id,
			data: JSON.stringify(membership),
			success: membershipSaved,
			dataType: 'text',
			contentType: 'application/json',
			error: function(result) {
				alert("Fehler beim Speichern");
			}
		});
	} else {
		// neue membership erstellen
		$.ajax({
			type: "POST",
			url: API + '/memberships/member/' + memberId,
			data: JSON.stringify(membership),
			success: membershipSaved,
			dataType: 'text',
			contentType: 'application/json',
			error: function(result) {
				alert("Fehler");
			}
		});
	}
}
//membership speichern
function membershipSaved(response) {
	if (response == 'OK') {
		$("#msg").html("<b>Membership gespeichert.</b>").show(); // meldung wird angeziegt
		window.setTimeout(function() { $("#msg").hide(); }, 2500); //countdown 2.5 sekunden lang, dann verschwindet meldung
		$("#membership-form").hide();
		resetMembershipForm();
		loadMemberships();
	} else {
		$("#msg").text(response).show();
	}
}

//membership löchen
function deleteMembership(id) {
	if (!confirm("Membership wirklich löschen?")) return;

	$.ajax({
		type: "DELETE",
		url: API + '/memberships/' + id,
		success: membershipDeleted,
		error: function(result) {
			alert("Fehler beim Löschen");
		}
	});
}

function membershipDeleted(response) {
	$("#msg").text("Membership gelöscht.").show(); //meldung anzeigen
	window.setTimeout(function() { $("#msg").hide(); }, 3000);//meldung mit timer verschwinden lassen
	loadMemberships();
}
